import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RiskAssessment, RiskAssessmentRequest } from './risk.model';

/** Seul endroit du front qui connaît les URL de MS5. */
@Injectable({ providedIn: 'root' })
export class RiskService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/risk-assessments';

  getAll(): Observable<RiskAssessment[]> { return this.http.get<RiskAssessment[]>(this.url); }

  analyse(body: RiskAssessmentRequest): Observable<RiskAssessment> {
    return this.http.post<RiskAssessment>(this.url, body);
  }
}
