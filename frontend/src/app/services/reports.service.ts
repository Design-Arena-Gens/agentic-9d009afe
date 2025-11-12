import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FinancialDashboard } from '../models/dashboard.model';

@Injectable({ providedIn: 'root' })
export class ReportsService {
  private http = inject(HttpClient);

  dashboard(start?: string, end?: string): Observable<FinancialDashboard> {
    const params: Record<string, string> = {};
    if (start) {
      params['start'] = start;
    }
    if (end) {
      params['end'] = end;
    }
    return this.http.get<FinancialDashboard>('reports/dashboard', { params });
  }
}
