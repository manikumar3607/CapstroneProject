import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { User, Customer } from '../../models';

export interface LoginResponse {
    token: string;
}

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private apiUrl = 'http://localhost:8080/auth';

    // ─── Signals ────────────────────────────────────────────────────────────
    private _token = signal<string | null>(localStorage.getItem('token'));
    private _role   = signal<string | null>(localStorage.getItem('role'));
    private _username = signal<string | null>(localStorage.getItem('username'));
 
    /** Reactive role signal— components can use effect() or computed() on this */
    readonly role = this._role.asReadonly();
    readonly username = this._username.asReadonly();
    readonly isLoggedIn = computed(() => !!this._token());

    constructor(private http: HttpClient) {}

    login(credentials: { username: string; password: string }): Observable<LoginResponse> {
        this.logout(); // Clear stale session before new login
        return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
            tap((response) => {
                const token = response.token;
                const payload = JSON.parse(atob(token.split('.')[1]));
                localStorage.setItem('token', token);
                localStorage.setItem('role', payload.role);
                localStorage.setItem('username', payload.sub);
                // Update signals so components reactively re-render
                this._token.set(token);
                this._role.set(payload.role);
                this._username.set(payload.sub);
            })
        );
    }

    register(customerData: any): Observable<Customer> {
        return this.http.post<Customer>(`${this.apiUrl}/register`, customerData);
    }

    logout(): void {
        localStorage.removeItem('token');
        localStorage.removeItem('role');
        localStorage.removeItem('username');
        this._token.set(null);
        this._role.set(null);
        this._username.set(null);
    }

    /** Kept for backward compat with templates that read this directly */
    get currentUserRole(): string | null {
        return this._role();
    }

    get currentUsername(): string | null {
        return this._username();
    }

    isAuthenticated(): boolean {
        return this.isLoggedIn();
    }
}
