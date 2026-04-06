import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { PolicyProductService } from '../../services/policy-product.service';
import { PolicyProduct } from '../../../../models';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-policy-product-list',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './policy-product-list.component.html',
  styleUrl: './policy-product-list.component.css'
})
export class PolicyProductListComponent implements OnInit {
  products: PolicyProduct[] = [];
  userRole: string | null = '';

  // Pagination
  currentPage = 1;
  itemsPerPage = 5;

  get paginatedProducts(): PolicyProduct[] {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return this.products.slice(start, start + this.itemsPerPage);
  }

  get totalPages(): number {
    return Math.ceil(this.products.length / this.itemsPerPage);
  }

  get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  constructor(
    private policyProductService: PolicyProductService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.userRole = this.authService.currentUserRole;
    this.loadProducts();
  }

  loadProducts(): void {
    this.policyProductService.getPolicyProducts().subscribe({
      next: (data) => this.products = data,
      error: (err) => console.error('Error fetching policy products', err)
    });
  }

  onAddProduct(): void {
    this.router.navigate(['/policy-products/add']);
  }

  toggleStatus(product: PolicyProduct): void {
    if (!product.id) return;
    this.policyProductService.toggleStatus(product.id).subscribe({
      next: (updated) => {
        const idx = this.products.findIndex(p => p.id === updated.id);
        if (idx !== -1) this.products[idx] = updated;
      },
      error: (err) => console.error('Error toggling product status', err)
    });
  }

  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) this.currentPage = page;
  }
}
