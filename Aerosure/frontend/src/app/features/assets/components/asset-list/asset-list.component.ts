import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AssetService } from '../../services/asset.service';
import { AuthService } from '../../../../core/services/auth.service';
import { AerospaceAsset } from '../../../../models';

@Component({
  selector: 'app-asset-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './asset-list.component.html',
  styleUrl: './asset-list.component.css'
})
export class AssetListComponent implements OnInit {
  assets: AerospaceAsset[] = [];
  userRole: string | null = '';

  currentPage = 1;
  itemsPerPage = 5;

  searchTerm = '';
  sortKey: 'id' | 'model' | 'value' = 'id';
  sortDirection: 'asc' | 'desc' = 'desc';
  isLoading = false;

  get filteredAssets(): AerospaceAsset[] {
    let filtered = this.assets;

    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(a => 
        a.id?.toString().includes(term) ||
        a.model?.toLowerCase().includes(term) ||
        a.serialNumber?.toLowerCase().includes(term)
      );
    }

    return filtered.sort((a, b) => {
      let valA: any, valB: any;
      
      if (this.sortKey === 'id') { valA = a.id; valB = b.id; }
      else if (this.sortKey === 'model') { valA = a.model; valB = b.model; }
      else { valA = a.estimatedValue; valB = b.estimatedValue; }

      if (valA < valB) return this.sortDirection === 'asc' ? -1 : 1;
      if (valA > valB) return this.sortDirection === 'asc' ? 1 : -1;
      return 0;
    });
  }

  get paginatedAssets(): AerospaceAsset[] {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredAssets.slice(start, start + this.itemsPerPage);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredAssets.length / this.itemsPerPage);
  }

  get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  constructor(
    private assetService: AssetService,
    private authService: AuthService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.userRole = this.authService.currentUserRole;
    this.isLoading = true;
    this.assetService.getAssets().subscribe({
      next: (data) => {
        this.assets = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error fetching assets', err);
        this.isLoading = false;
      }
    });
  }

  onAddAsset(): void {
    this.router.navigate(['/assets/add']);
  }

  onSort(key: 'id' | 'model' | 'value'): void {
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

  goBack(): void {
    this.location.back();
  }
}
