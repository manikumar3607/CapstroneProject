import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PolicyProduct } from '../../../models';

@Injectable({ providedIn: 'root' })
export class PolicyProductService {
    private apiUrl = 'http://localhost:8080/api/policy-products';
    
    constructor(private http: HttpClient) {}

    getPolicyProducts(): Observable<PolicyProduct[]> {
        return this.http.get<PolicyProduct[]>(this.apiUrl);
    }
    
    addPolicyProduct(product: PolicyProduct): Observable<PolicyProduct> {
        return this.http.post<PolicyProduct>(this.apiUrl, product);
    }

    toggleStatus(id: number): Observable<PolicyProduct> {
        return this.http.patch<PolicyProduct>(`${this.apiUrl}/${id}/toggle-status`, {});
    }
}
