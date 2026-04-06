import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { UserService } from '../../services/user.service';
import { User } from '../../../../models';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './user-management.component.html',
  styleUrl: './user-management.component.css'
})
export class UserManagementComponent implements OnInit {
  users: User[] = [];
  userForm!: FormGroup;
  editForm!: FormGroup;
  roles: string[] = ['UNDERWRITER', 'CLAIMS_OFFICER', 'ADMIN'];
  errorMessage = '';
  successMessage = '';
  isSubmitting = false;
  editingUserId: number | null = null;

  // Pagination
  currentPage = 1;
  itemsPerPage = 5;

  get paginatedUsers(): User[] {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return this.users.slice(start, start + this.itemsPerPage);
  }

  get totalPages(): number {
    return Math.ceil(this.users.length / this.itemsPerPage);
  }

  get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  constructor(
    private userService: UserService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadUsers();
  }

  initForm(): void {
    this.userForm = this.fb.group({
      username: ['', Validators.required],
      password: ['', [Validators.required, Validators.minLength(6)]],
      role: ['UNDERWRITER', Validators.required]
    });
    this.editForm = this.fb.group({
      username: ['', Validators.required],
      role: ['', Validators.required]
    });
  }

  loadUsers(): void {
    this.userService.getUsers().subscribe({
      next: (data) => this.users = data,
      error: (err) => console.error('Error fetching users', err)
    });
  }

  onSubmit(): void {
    if (this.userForm.invalid) {
      this.userForm.markAllAsTouched();
      return;
    }
    this.isSubmitting = true;
    this.errorMessage = '';
    this.successMessage = '';
    this.userService.createUser(this.userForm.value).subscribe({
      next: (newUser) => {
        this.successMessage = `User ${newUser.username} created successfully.`;
        this.userForm.reset({ role: 'UNDERWRITER' });
        this.loadUsers();
        this.isSubmitting = false;
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to create user. Username might be taken.';
        this.isSubmitting = false;
      }
    });
  }

  startEdit(user: User): void {
    this.editingUserId = user.id ?? null;
    this.editForm.patchValue({ username: user.username, role: user.role });
  }

  cancelEdit(): void {
    this.editingUserId = null;
  }

  saveEdit(userId: number | undefined): void {
    if (!userId || this.editForm.invalid) return;
    this.userService.updateUser(userId, this.editForm.value).subscribe({
      next: (updated) => {
        const idx = this.users.findIndex(u => u.id === updated.id);
        if (idx !== -1) this.users[idx] = updated;
        this.editingUserId = null;
        this.successMessage = 'User updated successfully.';
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.errorMessage = 'Failed to update user.';
        console.error(err);
      }
    });
  }

  deleteUser(id: number | undefined): void {
    if (!id) return;
    if (confirm('Are you sure you want to delete this user?')) {
      this.userService.deleteUser(id).subscribe({
        next: () => {
          this.successMessage = 'User deleted successfully.';
          this.loadUsers();
          setTimeout(() => this.successMessage = '', 3000);
        },
        error: () => { this.errorMessage = 'Failed to delete user.'; }
      });
    }
  }

  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) this.currentPage = page;
  }
}
