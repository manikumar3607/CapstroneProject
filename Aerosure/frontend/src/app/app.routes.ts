import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { LandingPageComponent } from './features/shared/components/landing-page/landing-page.component';

// Auth
import { LoginComponent } from './features/auth/components/login/login.component';
import { RegisterComponent } from './features/auth/components/register/register.component';

// Dashboard (Keep eager if it's the primary landing page after login, or lazy load if large)
import { DashboardComponent } from './features/dashboard/components/dashboard.component';

export const routes: Routes = [
    { path: '', component: LandingPageComponent },
    { path: 'home', component: LandingPageComponent },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },

    // Protected Routes Shell
    { 
        path: '', 
        component: DashboardComponent,
        canActivate: [authGuard],
        children: [
            { 
                path: 'dashboard', 
                loadComponent: () => import('./features/dashboard/components/dashboard-overview/dashboard-overview.component').then(m => m.DashboardOverviewComponent) 
            }, 
            
            // Admin Routes
            { 
                path: 'users', 
                loadComponent: () => import('./features/users/components/user-management/user-management.component').then(m => m.UserManagementComponent),
                data: { roles: ['ADMIN'] } 
            },
            { 
                path: 'policy-products', 
                loadComponent: () => import('./features/policy-products/components/policy-product-list/policy-product-list.component').then(m => m.PolicyProductListComponent),
                data: { roles: ['ADMIN'] } 
            },
            { 
                path: 'policy-products/add', 
                loadComponent: () => import('./features/policy-products/components/add-policy-product/add-policy-product.component').then(m => m.AddPolicyProductComponent),
                data: { roles: ['ADMIN'] } 
            },
            { 
                path: 'analytics', 
                loadComponent: () => import('./features/admin/components/admin-analytics/admin-analytics.component').then(m => m.AdminAnalyticsComponent),
                data: { roles: ['ADMIN'] } 
            },

            // Customer Routes
            { 
                path: 'customer-profile', 
                loadComponent: () => import('./features/customer/components/customer-profile/customer-profile.component').then(m => m.CustomerProfileComponent),
                data: { roles: ['CUSTOMER'] } 
            },
            { 
                path: 'assets', 
                loadComponent: () => import('./features/assets/components/asset-list/asset-list.component').then(m => m.AssetListComponent),
                data: { roles: ['CUSTOMER', 'ADMIN'] } 
            },
            { 
                path: 'assets/add', 
                loadComponent: () => import('./features/assets/components/add-asset/add-asset.component').then(m => m.AddAssetComponent),
                data: { roles: ['CUSTOMER'] } 
            },
            { 
                path: 'apply-policy', 
                loadComponent: () => import('./features/policies/components/apply-policy/apply-policy.component').then(m => m.ApplyPolicyComponent),
                data: { roles: ['CUSTOMER'] } 
            },
            { 
                path: 'submit-claim', 
                loadComponent: () => import('./features/claims/components/submit-claim/submit-claim.component').then(m => m.SubmitClaimComponent),
                data: { roles: ['CUSTOMER', 'UNDERWRITER', 'CLAIMS_OFFICER'] } 
            },

            // Shared / Role-specific Views
            { 
                path: 'policies', 
                loadComponent: () => import('./features/policies/components/policy-list/policy-list.component').then(m => m.PolicyListComponent) 
            },
            { 
                path: 'claims', 
                loadComponent: () => import('./features/claims/components/claim-list/claim-list.component').then(m => m.ClaimListComponent) 
            },
            { 
                path: 'reinsurance', 
                loadComponent: () => import('./features/reinsurance/components/reinsurance-list/reinsurance-list.component').then(m => m.ReinsuranceListComponent),
                data: { roles: ['ADMIN'] } 
            }
        ]
    },

    // Fallback
    { path: '**', redirectTo: 'dashboard' }
];
