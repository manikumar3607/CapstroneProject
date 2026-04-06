import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/services/auth.service';
import { PolicyService } from '../../../policies/services/policy.service';
import { ClaimService } from '../../../claims/services/claim.service';
import { AssetService } from '../../../assets/services/asset.service';
import { Policy, Claim, AerospaceAsset } from '../../../../models';

@Component({
  selector: 'app-dashboard-overview',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard-overview.component.html',
  styleUrls: ['./dashboard-overview.component.css']
})
export class DashboardOverviewComponent implements OnInit {
  username: string = '';
  role: string = '';

  activePoliciesCount: number = 0;
  totalRemainingCoverage: number = 0;
  averageCoveragePercent: number = 0;
  
  // Shared & Role Specific Counts
  totalAssetsCount: number = 0;
  totalInsuredValue: number = 0;
  pendingAssignmentPoliciesCount: number = 0;
  underReviewPoliciesCount: number = 0;
  unassignedClaimsCount: number = 0;
  assignedClaimsCount: number = 0;
  pendingClaimsCount: number = 0;

  constructor(
    private authService: AuthService,
    private policyService: PolicyService,
    private claimService: ClaimService,
    private assetService: AssetService
  ) { }

  ngOnInit() {
    this.username = this.authService.currentUsername || 'User';
    this.role = this.authService.currentUserRole || 'GUEST';
    this.loadData();
  }

  loadData() {
    this.fetchCommonStats();
    if (this.role === 'ADMIN') this.fetchAdminStats();
    if (this.role === 'CUSTOMER') this.fetchCustomerStats();
    if (this.role === 'UNDERWRITER') this.fetchUnderwriterStats();
    if (this.role === 'CLAIMS_OFFICER') this.fetchClaimsOfficerStats();
  }

  fetchCommonStats() {
    this.assetService.getAssets().subscribe({
      next: (assets: AerospaceAsset[]) => {
        this.totalAssetsCount = assets.length;
      },
      error: (err: any) => console.error('Error fetching assets', err)
    });

    this.policyService.getPolicies().subscribe({
      next: (policies: Policy[]) => {
        this.totalInsuredValue = policies
          .filter(p => p.status === 'APPROVED' || p.status === 'ACTIVE' || p.status === 'UNDER_REVIEW')
          .reduce((sum: number, p: Policy) => {
            const assetValue = p.assetEstimatedValue || p.aerospaceAsset?.estimatedValue || 0;
            const maxCoverage = p.maxCoverageAmount || p.policyProduct?.maxCoverageAmount || 0;
            // If we have both, the insured amount is the minimum. If one is missing, use the other.
            let insuredAmount = 0;
            if (assetValue && maxCoverage) insuredAmount = Math.min(assetValue, maxCoverage);
            else insuredAmount = assetValue || maxCoverage;
            
            return sum + insuredAmount;
          }, 0);
      },
      error: (err: any) => console.error('Error fetching policies for insured value', err)
    });
  }

  fetchAdminStats() {
    this.policyService.getPolicies().subscribe((policies: Policy[]) => {
      this.activePoliciesCount = policies.filter(p => p.status === 'ACTIVE').length;
      this.pendingAssignmentPoliciesCount = policies.filter(p => p.status === 'PENDING_ASSIGNMENT').length;
    });
    this.claimService.getClaims().subscribe((claims: Claim[]) => {
      this.pendingClaimsCount = claims.filter(c => c.status === 'PENDING_ASSIGNMENT' || c.status === 'UNDER_REVIEW').length;
    });
  }

  fetchCustomerStats() {
    this.policyService.getPolicies().subscribe({
      next: (policies: Policy[]) => {
        const active = policies.filter(p => p.status === 'ACTIVE' || p.status === 'APPROVED');
        this.activePoliciesCount = active.length;
        
        let totalLimit = 0;
        let totalPaid = 0;
        
        active.forEach(p => {
          const limit = p.aggregateLimit || p.policyProduct?.aggregateLimit || 0;
          totalLimit += limit;
          totalPaid += (p.totalPaidOut || 0);
        });

        this.totalRemainingCoverage = totalLimit - totalPaid;
        this.averageCoveragePercent = totalLimit > 0 ? ((totalLimit - totalPaid) / totalLimit) * 100 : 100;
      }
    });
    this.claimService.getClaims().subscribe({
      next: (claims: Claim[]) => {
        this.pendingClaimsCount = claims.filter(c => 
          c.status === 'PENDING_ASSIGNMENT' || c.status === 'UNDER_REVIEW').length;
      }
    });
  }

  fetchUnderwriterStats() {
    this.policyService.getPolicies().subscribe((policies: Policy[]) => {
        this.underReviewPoliciesCount = policies.filter(p => p.status === 'UNDER_REVIEW').length;
        this.activePoliciesCount = policies.filter(p => p.status === 'ACTIVE').length;
    });
  }

  fetchClaimsOfficerStats() {
    this.claimService.getClaims().subscribe((claims: Claim[]) => {
        this.assignedClaimsCount = claims.filter(c => c.status === 'UNDER_REVIEW').length;
        this.pendingClaimsCount = claims.filter(c => c.status === 'PENDING_ASSIGNMENT').length;
    });
  }
}
