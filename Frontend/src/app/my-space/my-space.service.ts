import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { MyClaim, MyClaimRequest, MyPayment, MyPolicy } from './my-space.model';

/** Données du client connecté. « me » : le serveur sait qui appelle grâce au jeton. */
@Injectable({ providedIn: 'root' })
export class MySpaceService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/me';

  policies(): Observable<MyPolicy[]> { return this.http.get<MyPolicy[]>(`${this.url}/policies`); }
  claims(): Observable<MyClaim[]> { return this.http.get<MyClaim[]>(`${this.url}/claims`); }
  payments(): Observable<MyPayment[]> { return this.http.get<MyPayment[]>(`${this.url}/payments`); }

  declareClaim(body: MyClaimRequest): Observable<MyClaim> {
    return this.http.post<MyClaim>(`${this.url}/claims`, body);
  }
}
