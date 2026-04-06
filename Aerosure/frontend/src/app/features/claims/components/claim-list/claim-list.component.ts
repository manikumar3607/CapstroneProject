import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ClaimService } from '../../services/claim.service';
import { UserService } from '../../../users/services/user.service';
import { AuthService } from '../../../../core/services/auth.service';
import { ChatService } from '../../../../core/services/chat.service';
import { Claim, User, Role } from '../../../../models';

@Component({
  selector: 'app-claim-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './claim-list.component.html',
  styleUrl: './claim-list.component.css'
})
export class ClaimListComponent implements OnInit {
  claims: Claim[] = [];
  officers: User[] = [];
  userRole: string | null = '';

  currentPage = 1;
  itemsPerPage = 5;
  
  searchTerm = '';
  statusFilter = '';
  sortKey: 'id' | 'amount' | 'status' = 'id';
  sortDirection: 'asc' | 'desc' = 'desc';
  isLoading = false;

  constructor(
    private claimService: ClaimService,
    private userService: UserService,
    private authService: AuthService,
    private chatService: ChatService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.userRole = this.authService.currentUserRole;
    this.loadClaims();
    if (this.userRole === Role.ADMIN) {
      this.loadOfficers();
    }
  }

  loadClaims(): void {
    this.isLoading = true;
    this.claimService.getClaims().subscribe({
      next: (data) => {
        this.claims = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error fetching claims', err);
        this.isLoading = false;
      }
    });
  }

  loadOfficers(): void {
    this.userService.getUsers().subscribe({
      next: (users) => this.officers = users.filter(u => u.role === Role.CLAIMS_OFFICER),
      error: (err: any) => console.error('Error fetching officers', err)
    });
  }

  get filteredClaims(): Claim[] {
    let filtered = this.claims;

    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(c => 
        c.id?.toString().includes(term) ||
        c.policy?.id?.toString().includes(term) ||
        c.claimAmount?.toString().includes(term)
      );
    }

    if (this.statusFilter) {
      filtered = filtered.filter(c => c.status === this.statusFilter);
    }

    return filtered.sort((a, b) => {
      let valA: any, valB: any;
      
      if (this.sortKey === 'id') { valA = a.id; valB = b.id; }
      else if (this.sortKey === 'amount') { valA = a.claimAmount; valB = b.claimAmount; }
      else { valA = a.status; valB = b.status; }

      if (valA < valB) return this.sortDirection === 'asc' ? -1 : 1;
      if (valA > valB) return this.sortDirection === 'asc' ? 1 : -1;
      return 0;
    });
  }

  get paginatedClaims(): Claim[] {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredClaims.slice(start, start + this.itemsPerPage);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredClaims.length / this.itemsPerPage);
  }

  get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  onSubmitClaim(): void {
    this.router.navigate(['/submit-claim']);
  }

  onAssignOfficer(claimId: number | undefined, event: any): void {
    const officerId = event.target.value;
    if (!claimId || !officerId) return;
    this.claimService.assignClaimsOfficer(claimId, parseInt(officerId)).subscribe({
      next: () => this.loadClaims(),
      error: (err: any) => console.error('Error assigning officer', err)
    });
  }

  onApprove(claimId: number | undefined): void {
    if(!claimId) return;
    this.claimService.approveClaim(claimId).subscribe({
      next: () => this.loadClaims(),
      error: (err: any) => console.error('Error approving claim', err)
    });
  }

  onReject(claimId: number | undefined): void {
    if(!claimId) return;
    if(confirm('Are you sure you want to reject this claim?')) {
      this.claimService.rejectClaim(claimId).subscribe({
        next: () => this.loadClaims(),
        error: (err: any) => console.error('Error fetching claims', err)
      });
    }
  }

  onSort(key: 'id' | 'amount' | 'status'): void {
    if (this.sortKey === key) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortKey = key;
      this.sortDirection = 'desc';
    }
  }

  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) this.currentPage = page;
  }

    onDownloadDocument(claimId: number | undefined, fileName: string): void {
        if (!claimId) return;
        this.isLoading = true;
        this.claimService.downloadDocument(claimId).subscribe({
            next: (blob) => {
                const url = window.URL.createObjectURL(blob);
                const link = document.createElement('a');
                link.href = url;
                link.download = fileName;
                link.click();
                window.URL.revokeObjectURL(url);
                this.isLoading = false;
            },
            error: (err) => {
                console.error('Error downloading document', err);
                this.isLoading = false;
                alert('Failed to download document. You may not have permission.');
            }
        });
    }

    onIndexForAI(claim: Claim): void {
        if (!claim.id || !claim.documentPath) return;
        this.isLoading = true;
        this.chatService.indexDocument(claim.id, claim.documentPath).subscribe({
            next: (msg) => {
                alert(msg);
                this.isLoading = false;
            },
            error: (err) => {
                console.error('Indexing failed', err);
                this.isLoading = false;
                alert('AI Indexing failed. Please ensure the file exists on the server.');
            }
        });
    }

    onAIVerify(claim: Claim): void {
        if (!claim.id) return;
        this.isLoading = true;
        this.claimService.verifyClaimWithAI(claim.id).subscribe({
            next: (verdict) => {
                alert(`AI Verification Complete!\n\nVerdict: ${verdict.approved ? 'Approved' : 'Rejected'}\nReason: ${verdict.reason}`);
                this.loadClaims(); // Reload to see updated status and AI Verdict
            },
            error: (err) => {
                console.error('AI Verification failed', err);
                this.isLoading = false;
                alert(`AI Verification failed.\nBackend Error: ${err.message || err.error?.message || err}`);
            }
        });
    }

    goBack(): void {
    this.location.back();
  }
}
