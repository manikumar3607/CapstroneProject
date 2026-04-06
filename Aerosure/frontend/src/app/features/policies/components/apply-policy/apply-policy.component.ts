import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { PolicyService } from '../../services/policy.service';
import { PolicyProductService } from '../../../policy-products/services/policy-product.service';
import { AssetService } from '../../../assets/services/asset.service';
import { PolicyProduct, AerospaceAsset } from '../../../../models';

@Component({
  selector: 'app-apply-policy',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './apply-policy.component.html',
  styleUrl: './apply-policy.component.css'
})
export class ApplyPolicyComponent implements OnInit {
  products: PolicyProduct[] = [];
  assets: AerospaceAsset[] = [];
  selectedProductId: number | null = null;
  assetId: number | null = null;
  paymentFrequency: string = 'ANNUAL';
  loading = false;
  error = '';

  constructor(
    private policyService: PolicyService,
    private policyProductService: PolicyProductService,
    private assetService: AssetService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.policyProductService.getPolicyProducts().subscribe({
      next: (data) => {
        this.products = data.filter(p => p.active !== false);
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching policy products', err);
        this.loading = false;
        this.error = 'Technical failure: Unable to load policy products.';
      }
    });

    this.assetService.getAssets().subscribe({
      next: (data) => this.assets = data,
      error: (err) => console.error('Error fetching assets', err)
    });
  }

  onSubmit(): void {
    if (!this.selectedProductId || !this.assetId) {
      this.error = 'Please select both a product and an asset.';
      return;
    }
    
    this.loading = true;
    this.error = '';
    const request = {
      policyProductId: this.selectedProductId,
      assetId: this.assetId,
      paymentFrequency: this.paymentFrequency
    };

    this.policyService.applyPolicy(request).subscribe({
      next: () => {
        this.router.navigate(['/policies']);
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to apply for policy. Ensure you don\'t have a pending application for this asset.';
        this.loading = false;
        console.error(err);
      }
    });
  }
}
