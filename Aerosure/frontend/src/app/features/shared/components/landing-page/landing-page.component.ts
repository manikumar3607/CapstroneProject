import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-landing-page',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './landing-page.component.html',
  styleUrls: ['./landing-page.component.css']
})
export class LandingPageComponent {
  features = [
    {
      title: 'Hull Insurance',
      description: 'Comprehensive coverage for your aerospace assets against physical damage and operational risks.',
      icon: 'ri-plane-line'
    },
    {
      title: 'Liability Coverage',
      description: 'Protection against third-party claims and legal obligations arising from aviation operations.',
      icon: 'ri-shield-user-line'
    },
    {
      title: 'Cargo & Logistics',
      description: 'Specialized insurance for air freight, ensuring your valuable shipments are always protected.',
      icon: 'ri-parachute-line'
    }
  ];
}
