import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AuthService]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('login() — should store token and update signals', () => {
    const fakePayload = btoa(JSON.stringify({ sub: 'testuser', role: 'CUSTOMER' }));
    const fakeToken = `header.${fakePayload}.sig`;

    service.login({ username: 'testuser', password: 'pass' }).subscribe();

    const req = httpMock.expectOne('http://localhost:8080/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({ token: fakeToken });

    expect(service.currentUserRole).toBe('CUSTOMER');
    expect(service.currentUsername).toBe('testuser');
    expect(service.isAuthenticated()).toBeTrue();
    expect(service.role()).toBe('CUSTOMER');        // signal check
    expect(service.isLoggedIn()).toBeTrue();         // computed signal
  });

  it('logout() — should clear signals and localStorage', () => {
    localStorage.setItem('token', 'sometoken');
    localStorage.setItem('role', 'ADMIN');
    localStorage.setItem('username', 'admin');

    service.logout();

    expect(service.currentUserRole).toBeNull();
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.role()).toBeNull();             // signal check
    expect(service.isLoggedIn()).toBeFalse();
  });

  it('register() — should POST to /auth/register', () => {
    const data = { username: 'newuser', password: 'pass', email: 'x@y.com' };
    service.register(data).subscribe();
    const req = httpMock.expectOne('http://localhost:8080/auth/register');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1 });
  });
});
