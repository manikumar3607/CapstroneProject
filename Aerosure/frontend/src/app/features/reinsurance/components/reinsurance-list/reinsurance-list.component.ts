import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReinsuranceService } from '../../services/reinsurance.service';
import { PolicyService } from '../../../policies/services/policy.service';
import { Reinsurance, Policy, ReinsuranceRequest } from '../../../../models';

@Component({
  selector: 'app-reinsurance-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reinsurance-list.component.html',
  styleUrl: './reinsurance-list.component.css'
})
export class ReinsuranceListComponent implements OnInit {
  reinsurances: Reinsurance[] = [];
  availablePolicies: Policy[] = [];
  
  showModal = false;
  newTreaty: ReinsuranceRequest = {
    policyId: 0,
    reinsurerName: '',
    sharePercentage: 10
  };

  constructor(
    private reinsuranceService: ReinsuranceService,
    private policyService: PolicyService
  ) {}

  ngOnInit(): void {
    this.loadReinsurances();
  }

  loadReinsurances() {
    this.reinsuranceService.getReinsurances().subscribe({
      next: (data) => this.reinsurances = data,
      error: (err) => console.error('Error fetching reinsurances', err)
    });
  }

  openModal() {
    this.showModal = true;
    this.newTreaty = { policyId: 0, reinsurerName: '', sharePercentage: 10 };
    
    // Load policies for the dropdown
    this.policyService.getPolicies().subscribe({
      next: (policies) => {
        // Only allow reinsurance on ACTIVE or APPROVED policies
        this.availablePolicies = policies.filter(p => p.status === 'ACTIVE' || p.status === 'APPROVED');
      },
      error: (err) => console.error('Error fetching policies', err)
    });
  }

  closeModal() {
    this.showModal = false;
  }

  createTreaty() {
    if (!this.newTreaty.policyId || !this.newTreaty.reinsurerName || !this.newTreaty.sharePercentage) return;

    this.reinsuranceService.addReinsurance(this.newTreaty).subscribe({
      next: () => {
        this.closeModal();
        this.loadReinsurances(); // Refresh the list
      },
      error: (err) => console.error('Error creating treaty', err)
    });
  }
}
