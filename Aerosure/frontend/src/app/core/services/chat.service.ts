import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = 'http://localhost:8080/api/ai';

  constructor(private http: HttpClient) { }

  ask(query: string): Observable<{ response: string }> {
    return this.http.post<{ response: string }>(`${this.apiUrl}/chat`, { query });
  }

  indexDocument(claimId: number, filePath: string): Observable<string> {
    return this.http.post(`${this.apiUrl}/index/${claimId}`, { filePath }, { responseType: 'text' });
  }
}
