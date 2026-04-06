import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ClaimService } from './claim.service';

describe('ClaimService', () => {
  let service: ClaimService;
  let httpMock: HttpTestingController;
  const BASE = 'http://localhost:8080/api/claims';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ClaimService]
    });
    service = TestBed.inject(ClaimService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => expect(service).toBeTruthy());

  it('getClaims() — should GET from /api/claims', () => {
    service.getClaims().subscribe(claims => expect(claims.length).toBe(2));
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 1 }, { id: 2 }]);
  });

  it('submitClaim() — should POST to /api/claims/submit', () => {
    const body = { policyId: 1, claimAmount: 50000, incidentDescription: 'Test' };
    service.submitClaim(body).subscribe();
    const req = httpMock.expectOne(`${BASE}/submit`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body.policyId).toBe(1);
    req.flush({ id: 10, status: 'PENDING_ASSIGNMENT' });
  });

  it('uploadDocument() — should POST multipart/form-data', () => {
    const file = new File(['content'], 'damage.pdf', { type: 'application/pdf' });
    service.uploadDocument(10, file).subscribe();
    const req = httpMock.expectOne(`${BASE}/10/upload`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body instanceof FormData).toBeTrue();
    req.flush({ id: 10 });
  });

  it('approveClaim() — should POST to /{id}/approve', () => {
    service.approveClaim(5).subscribe();
    const req = httpMock.expectOne(`${BASE}/5/approve`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 5, status: 'APPROVED' });
  });

  it('rejectClaim() — should POST to /{id}/reject', () => {
    service.rejectClaim(5).subscribe();
    const req = httpMock.expectOne(`${BASE}/5/reject`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 5, status: 'REJECTED' });
  });
});
