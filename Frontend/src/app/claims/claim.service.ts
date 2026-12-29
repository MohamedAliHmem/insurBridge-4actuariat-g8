import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Claim, ClaimRequest, ClaimStatus } from './claim.model';

/** Seul endroit du front qui connaît les URL de MS3. */
@Injectable({ providedIn: 'root' })
export class ClaimService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/claims';

  getAll(): Observable<Claim[]> { return this.http.get<Claim[]>(this.url); }

  create(body: ClaimRequest): Observable<Claim> { return this.http.post<Claim>(this.url, body); }

  /** MS3 attend le statut (et le montant pour une approbation) dans l'URL (@RequestParam), pas dans le corps. */
  updateStatus(id: number, status: ClaimStatus, approvedAmount?: number): Observable<Claim> {
    let params = new HttpParams().set('status', status);
    if (approvedAmount !== undefined) { params = params.set('approvedAmount', approvedAmount); }
    return this.http.patch<Claim>(`${this.url}/${id}/status`, null, { params });
  }
}
