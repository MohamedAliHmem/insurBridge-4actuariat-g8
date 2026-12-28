import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { InsuranceType, Policy, PolicyRequest, PolicyStatus } from './policy.model';

/** Seul endroit du front qui connaît les URL de MS2. */
@Injectable({ providedIn: 'root' })
export class PolicyService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/policies';

  getAll(): Observable<Policy[]> { return this.http.get<Policy[]>(this.url); }

  nextNumber(type: InsuranceType): Observable<{ policyNumber: string }> {
    return this.http.get<{ policyNumber: string }>(`${this.url}/next-number`, { params: { type } });
  }

  create(body: PolicyRequest): Observable<Policy> { return this.http.post<Policy>(this.url, body); }

  update(id: number, body: PolicyRequest): Observable<Policy> {
    return this.http.put<Policy>(`${this.url}/${id}`, body);
  }

  updateStatus(id: number, status: PolicyStatus): Observable<Policy> {
    return this.http.patch<Policy>(`${this.url}/${id}/status`, { status });
  }
}
