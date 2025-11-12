import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReportsService } from '../../services/reports.service';
import { FinancialDashboard } from '../../models/dashboard.model';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './dashboard-page.component.html',
  styleUrls: ['./dashboard-page.component.css']
})
export class DashboardPageComponent implements OnInit {
  private reportsService = inject(ReportsService);
  private fb = inject(NonNullableFormBuilder);

  dashboard?: FinancialDashboard;
  loading = false;
  filterForm = this.fb.group({
    start: [''],
    end: ['']
  });

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    const { start, end } = this.filterForm.getRawValue();
    this.reportsService.dashboard(start || undefined, end || undefined).subscribe({
      next: (data) => {
        this.dashboard = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }
}
