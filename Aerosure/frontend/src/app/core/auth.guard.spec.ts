import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { authGuard } from './auth.guard';
import { AuthService } from './services/auth.service';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';

class MockAuthService {
  private _role: string | null = null;
  set fakeRole(r: string | null) { this._role = r; }
  isAuthenticated() { return !!this._role; }
  get currentUserRole() { return this._role; }
}

class MockRouter {
  navigate = jasmine.createSpy('navigate');
}

describe('authGuard', () => {
  let authService: MockAuthService;
  let router: MockRouter;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useClass: MockAuthService },
        { provide: Router, useClass: MockRouter }
      ]
    });
    authService = TestBed.inject(AuthService) as any;
    router = TestBed.inject(Router) as any;
  });

  const makeRoute = (data: any) => ({ data } as unknown as ActivatedRouteSnapshot);
  const makeState = () => ({ url: '/dashboard' } as RouterStateSnapshot);

  it('should redirect to /login when not authenticated', () => {
    authService.fakeRole = null;
    const result = TestBed.runInInjectionContext(() =>
      authGuard(makeRoute({ roles: ['CUSTOMER'] }), makeState())
    );
    expect(result).toBeFalse();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('should allow access when role matches', () => {
    authService.fakeRole = 'CUSTOMER';
    const result = TestBed.runInInjectionContext(() =>
      authGuard(makeRoute({ roles: ['CUSTOMER'] }), makeState())
    );
    expect(result).toBeTrue();
  });

  it('should deny access when role does not match', () => {
    authService.fakeRole = 'CUSTOMER';
    const result = TestBed.runInInjectionContext(() =>
      authGuard(makeRoute({ roles: ['ADMIN'] }), makeState())
    );
    expect(result).toBeFalse();
    expect(router.navigate).toHaveBeenCalledWith(['/unauthorized']);
  });
});
