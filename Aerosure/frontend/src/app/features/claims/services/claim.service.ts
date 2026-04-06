import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Claim } from '../../../models';

@Injectable({ providedIn: 'root' })
export class ClaimService {
    private apiUrl = 'http://localhost:8080/api/claims';
    
    constructor(private http: HttpClient) {}

    getClaims(): Observable<Claim[]> {
        return this.http.get<Claim[]>(this.apiUrl);
    }
    
    submitClaim(request: any): Observable<Claim> {
        return this.http.post<Claim>(`${this.apiUrl}/submit`, request);
    }
    
    assignClaimsOfficer(claimId: number, officerId: number): Observable<Claim> {
        return this.http.post<Claim>(`${this.apiUrl}/${claimId}/assign/${officerId}`, {});
    }

    approveClaim(claimId: number): Observable<Claim> {
        return this.http.post<Claim>(`${this.apiUrl}/${claimId}/approve`, {});
    }

    rejectClaim(claimId: number): Observable<Claim> {
        return this.http.post<Claim>(`${this.apiUrl}/${claimId}/reject`, {});
    }

    uploadDocument(claimId: number, file: File): Observable<Claim> {
        const formData = new FormData();
        formData.append('file', file);
        return this.http.post<Claim>(`${this.apiUrl}/${claimId}/upload`, formData);
    }

    downloadDocument(claimId: number): Observable<Blob> {
        return this.http.get(`${this.apiUrl}/${claimId}/document`, {
            responseType: 'blob'
        });
    }

    verifyClaimWithAI(claimId: number): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/${claimId}/ai-verify`, {});
    }
}
