import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../../../models';

@Component({
  selector: 'app-customer-profile',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="p-4 md:p-8 max-w-4xl mx-auto animate-fade-in relative z-10 w-full">
      <div class="mb-8 border-b border-creamDark pb-6 flex justify-between items-end">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-wine/10 border border-wine/20 text-wine text-[10px] font-bold uppercase tracking-widest mb-4">
            User Registry
          </div>
          <h2 class="text-4xl font-extrabold text-wineDark tracking-tight">Customer Profile</h2>
          <p class="text-warmGray mt-2">Manage your aerospace insurance identity and contact details.</p>
        </div>
      </div>

      <div *ngIf="customer" class="glass-premium p-8 rounded-2xl border border-creamDark shadow-sm">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
          <div class="space-y-4">
            <div>
              <label class="block text-[10px] font-bold text-warmGray uppercase tracking-widest mb-1">Company Name</label>
              <p class="text-xl font-bold text-wineDark">{{ customer.companyName }}</p>
            </div>
            <div>
              <label class="block text-[10px] font-bold text-warmGray uppercase tracking-widest mb-1">Email Identifier</label>
              <p class="text-lg font-medium text-warmGray">{{ customer.contactEmail }}</p>
            </div>
          </div>
          <div class="space-y-4">
             <div>
              <label class="block text-[10px] font-bold text-warmGray uppercase tracking-widest mb-1">Fleet Identification</label>
              <p class="text-lg font-mono text-wineDark">{{ customer.user?.username }}</p>
            </div>
            <div>
              <label class="block text-[10px] font-bold text-warmGray uppercase tracking-widest mb-1">Member Since</label>
              <p class="text-lg text-warmGray">2024 (Genesis Block)</p>
            </div>
          </div>
        </div>
      </div>
      
      <div *ngIf="!customer" class="p-16 text-center bg-white border border-creamDark rounded-2xl">
         <i class="ri-loader-4-line animate-spin text-4xl text-wine/40"></i>
         <p class="text-warmGray mt-4 uppercase tracking-widest text-xs font-bold">Synchronizing Profile...</p>
      </div>
    </div>
  `,
  styles: [`
    :host { display: block; }
  `]
})
export class CustomerProfileComponent implements OnInit {
  customer: Customer | null = null;
  errorMessage = '';

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.customerService.getCurrentCustomer().subscribe({
      next: (data) => this.customer = data,
      error: (err: any) => {
        console.error('Failed to load profile', err);
        this.errorMessage = 'Profile sync failed. Please re-authenticate.';
      }
    });
  }
}
