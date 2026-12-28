import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Customer, CustomerRequest, CustomerStatus } from './customer.model';

/**
 * Seul endroit du front qui connaît les URL de MS1.
 * L'adresse est relative : le proxy (Angular en dev, Nginx en Docker) l'envoie à la Gateway.
 */
@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/customers';

  search(keyword: string, status: CustomerStatus | '', city: string): Observable<Customer[]> {
    let params = new HttpParams();
    if (keyword.trim()) { params = params.set('keyword', keyword.trim()); }
    if (status) { params = params.set('status', status); }
    if (city.trim()) { params = params.set('city', city.trim()); }
    return this.http.get<Customer[]>(this.url, { params });
  }

  create(body: CustomerRequest): Observable<Customer> {
    return this.http.post<Customer>(this.url, body);
  }

  update(id: number, body: CustomerRequest): Observable<Customer> {
    return this.http.put<Customer>(`${this.url}/${id}`, body);
  }

  updateStatus(id: number, status: CustomerStatus): Observable<Customer> {
    return this.http.patch<Customer>(`${this.url}/${id}/status`, { status });
  }
}
