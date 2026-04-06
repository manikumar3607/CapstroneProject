import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.css']
})
export class SidebarComponent implements OnInit {
  @Output() closeSidebar = new EventEmitter<void>();
  role: string | null = '';
  username: string | null = '';

  constructor(private authService: AuthService, private router: Router) { }

  ngOnInit() {
    this.role = this.authService.currentUserRole;
    this.username = this.authService.currentUsername;
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
