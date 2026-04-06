import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { ClaimService } from '../../services/claim.service';

@Component({
  selector: 'app-submit-claim',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './submit-claim.component.html',
  styleUrl: './submit-claim.component.css'
})
export class SubmitClaimComponent implements OnInit {
  policyId: number | null = null;
  amount: number | null = null;
  incidentDescription: string = '';
  selectedFile: File | null = null;
  filePreviewName: string = '';
  loading = false;
  uploadLoading = false;
  error = '';
  success = '';
  submittedClaimId: number | null = null;

  constructor(
    private claimService: ClaimService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    const policyIdParam = this.route.snapshot.queryParamMap.get('policyId');
    if (policyIdParam) {
      this.policyId = parseInt(policyIdParam);
    }
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.selectedFile = input.files[0];
      this.filePreviewName = this.selectedFile.name;
    }
  }

  onSubmit(): void {
    if (!this.policyId || !this.amount || this.amount <= 0) {
      this.error = 'Please fill all required fields properly.';
      return;
    }
    if (!this.incidentDescription.trim()) {
      this.error = 'Please provide an incident description.';
      return;
    }
    
    this.loading = true;
    this.error = '';
    const request = {
      policyId: this.policyId,
      claimAmount: this.amount,
      incidentDescription: this.incidentDescription.trim()
    };

    this.claimService.submitClaim(request).subscribe({
      next: (claim) => {
        this.submittedClaimId = claim.id!;
        this.success = `Claim #${claim.id} submitted successfully!`;
        this.loading = false;

        // If a file is selected, upload it right after submission
        if (this.selectedFile) {
          this.uploadDocument(claim.id!);
        } else {
          setTimeout(() => this.router.navigate(['/claims']), 1500);
        }
      },
      error: (err) => {
        this.error = err.error?.message || err.message || 'Failed to submit claim.';
        this.loading = false;
        console.error(err);
      }
    });
  }

  uploadDocument(claimId: number): void {
    if (!this.selectedFile) return;
    this.uploadLoading = true;
    this.claimService.uploadDocument(claimId, this.selectedFile).subscribe({
      next: () => {
        this.uploadLoading = false;
        setTimeout(() => this.router.navigate(['/claims']), 1500);
      },
      error: (err) => {
        // Document upload failed but claim was submitted - inform user
        this.error = 'Claim submitted but document upload failed. You can continue without the document.';
        this.uploadLoading = false;
        setTimeout(() => this.router.navigate(['/claims']), 2500);
      }
    });
  }
}
