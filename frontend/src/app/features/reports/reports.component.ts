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
          <p class="text-sm text-[var(--muted-foreground)]">Review attendance summaries and export CSV</p>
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
      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-4 grid grid-cols-1 sm:grid-cols-4 gap-4 items-end">
        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Class</label>
          <select
            [(ngModel)]="classId"
            class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm"
          >
            <option value="">All Classes</option>
            @for (c of classes(); track c.id) {
              <option [value]="c.id">{{ c.name || c.className || ('Class #' + c.id) }}</option>
            }
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Start Date</label>
          <input type="date" [(ngModel)]="startDate" class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm font-mono" />
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">End Date</label>
          <input type="date" [(ngModel)]="endDate" class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm font-mono" />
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
                <th class="px-4 py-3 font-medium">Student</th>
                <th class="px-4 py-3 font-medium">Present</th>
                <th class="px-4 py-3 font-medium">Absent</th>
                <th class="px-4 py-3 font-medium">Late</th>
                <th class="px-4 py-3 font-medium text-right">Rate</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-[var(--border)]">
              @for (row of rows(); track $index) {
                <tr class="hover:bg-[var(--muted)]/30">
                  <td class="px-4 py-3 font-medium">{{ row.studentName || row.name || ('Record #' + ($index + 1)) }}</td>
                  <td class="px-4 py-3 font-mono text-emerald-600">{{ row.presentCount ?? 0 }}</td>
                  <td class="px-4 py-3 font-mono text-red-600">{{ row.absentCount ?? 0 }}</td>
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
  startDate = '';
  endDate = '';

  ngOnInit(): void {
    this.api.getClasses().subscribe({ next: (d) => this.classes.set(d || []), error: () => {} });
    this.loadReports();
  }

  loadReports(): void {
    this.api.getReports({ classId: this.classId, startDate: this.startDate, endDate: this.endDate }).subscribe({
      next: (data) => this.rows.set(Array.isArray(data) ? data : data?.records || []),
      error: () => this.rows.set([]),
    });
  }

  exportCsv(): void {
    const data = this.rows();
    if (!data.length) {
      this.toast.show('Nothing to export');
      return;
    }
    const headers = ['Student', 'Present', 'Absent', 'Late', 'Rate'];
    const lines = [
      headers.join(','),
      ...data.map((r) =>
        [
          `"${r.studentName || r.name || ''}"`,
          r.presentCount ?? 0,
          r.absentCount ?? 0,
          r.lateCount ?? 0,
          `${r.attendancePercentage ?? 0}%`,
        ].join(',')
      ),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `attendance-report-${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
