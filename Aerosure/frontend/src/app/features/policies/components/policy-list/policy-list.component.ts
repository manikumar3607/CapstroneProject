import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PolicyService } from '../../services/policy.service';
import { UserService } from '../../../users/services/user.service';
import { Policy, User, Role } from '../../../../models';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-policy-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './policy-list.component.html',
  styleUrl: './policy-list.component.css'
})
export class PolicyListComponent implements OnInit {
  policies: Policy[] = [];
  underwriters: User[] = [];
  userRole: string | null = '';
  
  currentPage = 1;
  itemsPerPage = 5;
  
  searchTerm = '';
  statusFilter = '';
  sortKey: 'id' | 'premium' | 'status' = 'id';
  sortDirection: 'asc' | 'desc' = 'desc';
  isLoading = false;

  constructor(
    private policyService: PolicyService,
    private userService: UserService,
    private authService: AuthService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.userRole = this.authService.currentUserRole;
    this.loadPolicies();
    if (this.userRole === Role.ADMIN) {
      this.loadUnderwriters();
    }
  }

  loadPolicies(): void {
    this.isLoading = true;
    this.policyService.getPolicies().subscribe({
      next: (data) => {
        this.policies = data;
        this.isLoading = false;
      },
      error: (err: any) => {
        console.error('Error fetching policies', err);
        this.isLoading = false;
      }
    });
  }

  loadUnderwriters(): void {
    this.userService.getUsers().subscribe({
      next: (users) => this.underwriters = users.filter(u => u.role === Role.UNDERWRITER),
      error: (err: any) => console.error('Error fetching underwriters', err)
    });
  }

  get filteredPolicies(): Policy[] {
    let filtered = this.policies;

    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(p =>
        p.id?.toString().includes(term) ||
        p.assetModel?.toLowerCase().includes(term) ||
        p.assetSerialNumber?.toLowerCase().includes(term) ||
        p.productName?.toLowerCase().includes(term)
      );
    }

    if (this.statusFilter) {
      filtered = filtered.filter(p => p.status === this.statusFilter);
    }

    return filtered.sort((a, b) => {
      let valA: any, valB: any;
      
      if (this.sortKey === 'id') { valA = a.id; valB = b.id; }
      else if (this.sortKey === 'premium') { valA = a.premium; valB = b.premium; }
      else { valA = a.status; valB = b.status; }

      if (valA < valB) return this.sortDirection === 'asc' ? -1 : 1;
      if (valA > valB) return this.sortDirection === 'asc' ? 1 : -1;
      return 0;
    });
  }

  get paginatedPolicies(): Policy[] {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredPolicies.slice(start, start + this.itemsPerPage);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredPolicies.length / this.itemsPerPage);
  }

  /** Active policies expiring within 30 days — used for expiry alert banner */
  get expiringPolicies(): Policy[] {
    const now = new Date();
    const thirtyDays = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000);
    return this.policies.filter(p =>
      p.status === 'ACTIVE' &&
      p.expiryDate &&
      new Date(p.expiryDate) > now &&
      new Date(p.expiryDate) <= thirtyDays
    );
  }

  get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  onApplyPolicy(): void {
    this.router.navigate(['/apply-policy']);
  }

  onAssignUnderwriter(policyId: number | undefined, event: any): void {
    const underwriterId = event.target.value;
    if (!policyId || !underwriterId) return;
    this.policyService.assignUnderwriter(policyId, parseInt(underwriterId)).subscribe({
      next: () => this.loadPolicies(),
      error: (err: any) => console.error('Error assigning underwriter', err)
    });
  }

  onApprove(policyId: number | undefined): void {
    if(!policyId) return;
    this.policyService.approvePolicy(policyId).subscribe({
      next: () => this.loadPolicies(),
      error: (err: any) => console.error('Error approving policy', err)
    });
  }

  onReject(policyId: number | undefined): void {
    if(!policyId) return;
    if(confirm('Are you sure you want to reject this policy?')) {
      this.policyService.rejectPolicy(policyId).subscribe({
        next: () => this.loadPolicies(),
        error: (err: any) => console.error('Error rejecting policy', err)
      });
    }
  }

  onPay(policyId: number | undefined): void {
    if(!policyId) return;
    this.policyService.payPolicy(policyId).subscribe({
      next: () => {
        alert('Payment successful! Policy is now ACTIVE.');
        this.loadPolicies();
      },
      error: (err) => console.error('Error processing payment', err)
    });
  }

  onRenew(policyId: number | undefined): void {
    if(!policyId) return;
    if(confirm('Are you sure you want to renew this policy? This will reset your aggregate limit.')) {
        this.policyService.renewPolicy(policyId).subscribe({
            next: () => {
                alert('Policy renewed successfully!');
                this.loadPolicies();
            },
            error: (err) => alert(err.error?.message || 'Renewal failed.')
        });
    }
  }

  onClaim(policyId: number | undefined): void {
    if(!policyId) return;
    this.router.navigate(['/submit-claim'], { queryParams: { policyId } });
  }

  onSort(key: 'id' | 'premium' | 'status'): void {
    if (this.sortKey === key) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortKey = key;
      this.sortDirection = 'desc';
    }
  }

  // --- Underwriter Risk Override ---
  editingPolicyId: number | null = null;
  editRiskScore: number = 1.0;
  editPremium: number = 0;

  onEditRisk(policy: Policy): void {
    this.editingPolicyId = policy.id!;
    this.editRiskScore = policy.riskScore;
    this.editPremium = policy.premium;
  }

  onCancelEditRisk(): void {
    this.editingPolicyId = null;
  }

  onSaveRisk(policyId: number): void {
    this.policyService.updateRisk(policyId, {
      riskScore: this.editRiskScore,
      premium: this.editPremium
    }).subscribe({
      next: () => {
        this.editingPolicyId = null;
        this.loadPolicies();
      },
      error: (err: any) => console.error('Error updating risk', err)
    });
  }

  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) this.currentPage = page;
  }

  goBack(): void {
    this.location.back();
  }
}
