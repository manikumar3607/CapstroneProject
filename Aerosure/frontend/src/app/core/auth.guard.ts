import { inject } from '@angular/core';
import { Router, type CanActivateFn } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
    const router = inject(Router);
    const token = localStorage.getItem('token');
    const userRole = localStorage.getItem('role');

    if (!token) {
        router.navigate(['/login']);
        return false;
    }

    // Check expected roles if defined in route data
    const expectedRoles: string[] = route.data['roles'];
    if (expectedRoles && expectedRoles.length > 0) {
        if (!userRole || !expectedRoles.includes(userRole)) {
            router.navigate(['/dashboard']);
            return false;
        }
    }

    return true;
};
