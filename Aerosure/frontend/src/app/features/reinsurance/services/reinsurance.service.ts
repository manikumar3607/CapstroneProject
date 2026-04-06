import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Reinsurance, ReinsuranceRequest } from '../../../models';

@Injectable({ providedIn: 'root' })
export class ReinsuranceService {
    private apiUrl = 'http://localhost:8080/api/reinsurances';
    
    constructor(private http: HttpClient) {}

    getReinsurances(): Observable<Reinsurance[]> {
        return this.http.get<Reinsurance[]>(this.apiUrl);
    }
    
    addReinsurance(request: ReinsuranceRequest): Observable<Reinsurance> {
        return this.http.post<Reinsurance>(this.apiUrl, request);
    }
}
