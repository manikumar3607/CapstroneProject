import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PolicyProductService } from '../../services/policy-product.service';
import { PolicyProduct } from '../../../../models';

@Component({
  selector: 'app-add-policy-product',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-policy-product.component.html',
  styleUrl: './add-policy-product.component.css'
})
export class AddPolicyProductComponent {
  product: PolicyProduct = {
    name: '',
    baseRate: 0,
    description: '',
    durationInMonths: 12,
    maxCoverageAmount: 0,
    aggregateLimit: 0,
    deductibleAmount: 0,
    minClaimIntervalDays: 30
  };
  loading = false;
  error = '';

  constructor(
    private policyProductService: PolicyProductService,
    private router: Router
  ) {}

  onSubmit(): void {
    if (!this.product.name || this.product.baseRate <= 0) {
      this.error = 'Please provide valid details.';
      return;
    }
    
    this.loading = true;
    this.policyProductService.addPolicyProduct(this.product).subscribe({
      next: () => {
        this.router.navigate(['/policy-products']);
      },
      error: (err: any) => {
        this.error = 'Failed to add policy product.';
        this.loading = false;
        console.error(err);
      }
    });
  }
}
