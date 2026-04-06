import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AssetService } from '../../services/asset.service';
import { CustomerService } from '../../../customer/services/customer.service';
import { AerospaceAsset, Customer } from '../../../../models';

@Component({
  selector: 'app-add-asset',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './add-asset.component.html',
  styleUrl: './add-asset.component.css'
})
export class AddAssetComponent implements OnInit {
  assetForm!: FormGroup;
  currentCustomer: Customer | null = null;
  isLoading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private assetService: AssetService,
    private customerService: CustomerService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadCurrentCustomer();
  }

  initForm(): void {
    this.assetForm = this.fb.group({
      model: ['', Validators.required],
      manufacturer: ['', Validators.required],
      serialNumber: ['', Validators.required],
      manufacturingYear: ['', [Validators.required, Validators.min(1900), Validators.max(new Date().getFullYear())]],
      estimatedValue: ['', [Validators.required, Validators.min(1)]]
    });
  }

  loadCurrentCustomer(): void {
    this.customerService.getCurrentCustomer().subscribe({
      next: (customer: Customer) => this.currentCustomer = customer,
      error: (err: any) => {
        console.error('Failed to load customer', err);
        this.errorMessage = 'Could not verify your customer profile. Please try logging in again.';
      }
    });
  }

  onSubmit(): void {
    if (this.assetForm.invalid || !this.currentCustomer || !this.currentCustomer.id) {
      this.assetForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    
    const newAsset: AerospaceAsset = this.assetForm.value;

    this.assetService.addAsset(this.currentCustomer.id, newAsset).subscribe({
      next: () => {
        this.isLoading = false;
        this.router.navigate(['/assets']);
      },
      error: (err: any) => {
        console.error('Failed to add asset', err);
        this.errorMessage = 'Failed to add asset. Please try again.';
        this.isLoading = false;
      }
    });
  }
}
