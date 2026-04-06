import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { PolicyService } from '../../../policies/services/policy.service';
import { ClaimService } from '../../../claims/services/claim.service';
import { AssetService } from '../../../assets/services/asset.service';
import { UserService } from '../../../users/services/user.service';
import { PolicyProductService } from '../../../policy-products/services/policy-product.service';

@Component({
  selector: 'app-admin-analytics',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-analytics.component.html',
  styleUrl: './admin-analytics.component.css'
})
export class AdminAnalyticsComponent implements OnInit {
  // Stats
  activePolicies = 0;
  underReviewPolicies = 0;
  pendingAssignmentPolicies = 0;
  approvedPolicies = 0;
  rejectedPolicies = 0;
  totalPolicies = 0;
  totalPremium = 0;

  // Claim stats
  approvedClaims = 0;
  underReviewClaims = 0;
  pendingAssignmentClaims = 0;
  rejectedClaims = 0;
  totalClaims = 0;
  totalClaimAmount = 0;

  // Asset stats 
  totalAssets = 0;
  totalPortfolioValue = 0;

  // User stats  
  adminCount = 0;
  underwriterCount = 0;
  claimsOfficerCount = 0;
  customerCount = 0;
  totalUsers = 0;

  // Product stats
  activeProducts = 0;
  inactiveProducts = 0;

  constructor(
    private policyService: PolicyService,
    private claimService: ClaimService,
    private assetService: AssetService,
    private userService: UserService,
    private policyProductService: PolicyProductService,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.policyService.getPolicies().subscribe(policies => {
      this.totalPolicies = policies.length;
      this.activePolicies = policies.filter(p => p.status === 'ACTIVE').length;
      this.underReviewPolicies = policies.filter(p => p.status === 'UNDER_REVIEW').length;
      this.pendingAssignmentPolicies = policies.filter(p => p.status === 'PENDING_ASSIGNMENT').length;
      this.approvedPolicies = policies.filter(p => p.status === 'APPROVED').length;
      this.rejectedPolicies = policies.filter(p => p.status === 'REJECTED').length;
      this.totalPremium = policies.reduce((sum, p) => sum + (p.premium || 0), 0);
      
      // Calculate Total Insured Value (Portfolio Value) - Only for PAID and ACTIVE policies
      this.totalPortfolioValue = policies
        .filter(p => p.status === 'ACTIVE' || p.status === 'APPROVED' || p.status === 'UNDER_REVIEW')
        .reduce((sum, p) => {
           const assetValue = p.assetEstimatedValue || p.aerospaceAsset?.estimatedValue || 0;
           const maxCoverage = p.maxCoverageAmount || p.policyProduct?.maxCoverageAmount || 0;
           
           let insuredAmount = 0;
           if (assetValue && maxCoverage) insuredAmount = Math.min(assetValue, maxCoverage);
           else insuredAmount = assetValue || maxCoverage;

           return sum + insuredAmount;
        }, 0);
    });

    this.claimService.getClaims().subscribe(claims => {
      this.totalClaims = claims.length;
      this.approvedClaims = claims.filter(c => c.status === 'APPROVED').length;
      this.underReviewClaims = claims.filter(c => c.status === 'UNDER_REVIEW').length;
      this.pendingAssignmentClaims = claims.filter(c => c.status === 'PENDING_ASSIGNMENT').length;
      this.rejectedClaims = claims.filter(c => c.status === 'REJECTED').length;
      this.totalClaimAmount = claims.reduce((sum, c) => sum + (c.claimAmount || 0), 0);
    });

    this.assetService.getAssets().subscribe(assets => {
      this.totalAssets = assets.length;
    });

    this.userService.getUsers().subscribe(users => {
      this.totalUsers = users.length;
      this.adminCount = users.filter(u => u.role === 'ADMIN').length;
      this.underwriterCount = users.filter(u => u.role === 'UNDERWRITER').length;
      this.claimsOfficerCount = users.filter(u => u.role === 'CLAIMS_OFFICER').length;
      this.customerCount = users.filter(u => u.role === 'CUSTOMER').length;
    });

    this.policyProductService.getPolicyProducts().subscribe(products => {
      this.activeProducts = products.filter(p => p.active !== false).length;
      this.inactiveProducts = products.filter(p => p.active === false).length;
    });
  }

  policyBarWidth(count: number): string {
    if (this.totalPolicies === 0) return '0%';
    return Math.round((count / this.totalPolicies) * 100) + '%';
  }

  claimBarWidth(count: number): string {
    if (this.totalClaims === 0) return '0%';
    return Math.round((count / this.totalClaims) * 100) + '%';
  }

  userBarWidth(count: number): string {
    if (this.totalUsers === 0) return '0%';
    return Math.round((count / this.totalUsers) * 100) + '%';
  }

  goBack(): void {
    this.location.back();
  }
}
