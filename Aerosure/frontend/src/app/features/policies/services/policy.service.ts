import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Policy } from '../../../models';

@Injectable({ providedIn: 'root' })
export class PolicyService {
    private apiUrl = 'http://localhost:8080/api/policies';
    
    constructor(private http: HttpClient) {}

    getPolicies(): Observable<Policy[]> {
        return this.http.get<Policy[]>(this.apiUrl);
    }
    
    applyPolicy(request: any): Observable<Policy> {
        return this.http.post<Policy>(`${this.apiUrl}/apply`, request);
    }
    
    assignUnderwriter(policyId: number, underwriterId: number): Observable<Policy> {
        return this.http.post<Policy>(`${this.apiUrl}/${policyId}/assign/${underwriterId}`, {});
    }

    payPolicy(policyId: number): Observable<Policy> {
        return this.http.post<Policy>(`${this.apiUrl}/${policyId}/pay`, {});
    }

    approvePolicy(policyId: number): Observable<Policy> {
        return this.http.post<Policy>(`${this.apiUrl}/${policyId}/approve`, {});
    }

    rejectPolicy(policyId: number): Observable<Policy> {
        return this.http.post<Policy>(`${this.apiUrl}/${policyId}/reject`, {});
    }

    renewPolicy(policyId: number): Observable<Policy> {
        return this.http.post<Policy>(`${this.apiUrl}/${policyId}/renew`, {});
    }

    updateRisk(policyId: number, body: { riskScore: number; premium: number }): Observable<Policy> {
        return this.http.put<Policy>(`${this.apiUrl}/${policyId}/risk`, body);
    }
}
