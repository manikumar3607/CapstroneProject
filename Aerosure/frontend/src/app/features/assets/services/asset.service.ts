import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AerospaceAsset } from '../../../models';

@Injectable({ providedIn: 'root' })
export class AssetService {
    private apiUrl = 'http://localhost:8080/api/assets';
    
    constructor(private http: HttpClient) {}

    getAssets(): Observable<AerospaceAsset[]> {
        return this.http.get<AerospaceAsset[]>(this.apiUrl);
    }
    
    getAssetsByCustomerId(customerId: number): Observable<AerospaceAsset[]> {
        return this.http.get<AerospaceAsset[]>(`${this.apiUrl}/customer/${customerId}`);
    }
    
    addAsset(customerId: number, asset: AerospaceAsset): Observable<AerospaceAsset> {
        return this.http.post<AerospaceAsset>(`${this.apiUrl}/${customerId}`, asset);
    }
}
