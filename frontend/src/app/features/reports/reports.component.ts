import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule, Download, Filter } from 'lucide-angular';
import { ApiService } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 class="text-2xl font-semibold tracking-tight">Attendance Reports</h1>
          <p class="text-sm text-[var(--muted-foreground)]">Review daily & class attendance summaries and export CSV</p>
        </div>
        <button
          type="button"
          (click)="exportCsv()"
          class="inline-flex items-center gap-2 px-4 py-2 rounded-lg border border-[var(--border)] bg-[var(--card)] hover:bg-[var(--muted)] text-sm font-medium transition-colors cursor-pointer"
        >
          <lucide-icon [img]="DownloadIcon" class="w-4 h-4"></lucide-icon>
          <span>Export CSV</span>
        </button>
      </div>

      <!-- Filters -->
      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-4 grid grid-cols-1 sm:grid-cols-3 gap-4 items-end">
        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Class (optional)</label>
          <select
            [(ngModel)]="classId"
            class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm"
          >
            <option value="">All Classes (Daily Report)</option>
            @for (c of classes(); track c.id) {
              <option [value]="c.id">{{ c.className || c.name || ('Class #' + c.id) }}</option>
            }
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Date</label>
          <input type="date" [(ngModel)]="reportDate" class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm font-mono" />
        </div>
        <button
          type="button"
          (click)="loadReports()"
          class="h-10 px-4 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium inline-flex items-center justify-center gap-2 cursor-pointer"
        >
          <lucide-icon [img]="FilterIcon" class="w-4 h-4"></lucide-icon>
          <span>Apply Filters</span>
        </button>
      </div>

      <!-- Table -->
      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="bg-[var(--muted)]/60 text-xs uppercase tracking-wider text-[var(--muted-foreground)] border-b border-[var(--border)]">
              <tr>
                <th class="px-4 py-3 font-medium">Student / Metric</th>
                <th class="px-4 py-3 font-medium">Present</th>
                <th class="px-4 py-3 font-medium">Absent</th>
                <th class="px-4 py-3 font-medium">Late</th>
                <th class="px-4 py-3 font-medium text-right">Rate</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-[var(--border)]">
              @for (row of rows(); track $index) {
                <tr class="hover:bg-[var(--muted)]/30">
                  <td class="px-4 py-3 font-medium">{{ row.studentName || row.className || row.name || ('Record #' + ($index + 1)) }}</td>
                  <td class="px-4 py-3 font-mono text-emerald-600">{{ row.presentCount ?? row.presentDays ?? 0 }}</td>
                  <td class="px-4 py-3 font-mono text-red-600">{{ row.absentCount ?? row.absentDays ?? 0 }}</td>
                  <td class="px-4 py-3 font-mono text-amber-600">{{ row.lateCount ?? 0 }}</td>
                  <td class="px-4 py-3 font-mono text-right font-semibold">{{ row.attendancePercentage ?? 0 }}%</td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="5" class="px-4 py-10 text-center text-sm text-[var(--muted-foreground)]">
                    No report data available for the selected filters.
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `,
})
export class ReportsComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  readonly DownloadIcon = Download;
  readonly FilterIcon = Filter;

  readonly classes = signal<any[]>([]);
  readonly rows = signal<any[]>([]);

  classId = '';
  reportDate = new Date().toISOString().slice(0, 10);

  ngOnInit(): void {
    this.api.getClasses().subscribe({ next: (d) => this.classes.set(d || []), error: () => {} });
    this.loadReports();
  }

  loadReports(): void {
    const obs$ = this.classId
      ? this.api.getClassSummaryReport(this.classId)
      : this.api.getDailyReport(this.reportDate);

    obs$.subscribe({
      next: (data) => {
        if (Array.isArray(data)) {
          this.rows.set(data);
        } else if (data && Array.isArray(data.records)) {
          this.rows.set(data.records);
        } else if (data) {
          this.rows.set([data]);
        } else {
          this.rows.set([]);
        }
      },
      error: () => this.rows.set([]),
    });
  }

  exportCsv(): void {
    const data = this.rows();
    if (!data.length) {
      this.toast.show('Nothing to export');
      return;
    }
    const headers = ['Name', 'Present', 'Absent', 'Late', 'Rate'];
    const lines = [
      headers.join(','),
      ...data.map((r) =>
        [
          `"${r.studentName || r.className || r.name || ''}"`,
          r.presentCount ?? r.presentDays ?? 0,
          r.absentCount ?? r.absentDays ?? 0,
          r.lateCount ?? 0,
          `${r.attendancePercentage ?? 0}%`,
        ].join(',')
      ),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `attendance-report-${this.reportDate}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
