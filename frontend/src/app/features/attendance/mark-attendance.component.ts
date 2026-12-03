import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule, CheckCheck, Save, Search } from 'lucide-angular';
import { ApiService, AttendanceMarkPayload, AttendanceStatus } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-mark-attendance',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 class="text-2xl font-semibold tracking-tight">Mark Attendance</h1>
          <p class="text-sm text-[var(--muted-foreground)]">Select a class and date to record student attendance</p>
        </div>
        <div class="flex items-center gap-2">
          <button
            type="button"
            (click)="markAllPresent()"
            class="inline-flex items-center gap-2 px-3.5 py-2 rounded-lg border border-[var(--border)] bg-[var(--card)] hover:bg-[var(--muted)] text-sm font-medium transition-colors cursor-pointer"
          >
            <lucide-icon [img]="CheckCheckIcon" class="w-4 h-4 text-emerald-600"></lucide-icon>
            <span>Mark All Present</span>
          </button>
          <button
            type="button"
            (click)="saveAttendance()"
            [disabled]="saving()"
            class="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 disabled:opacity-60 text-white text-sm font-medium transition-colors cursor-pointer"
          >
            <lucide-icon [img]="SaveIcon" class="w-4 h-4"></lucide-icon>
            <span>{{ saving() ? 'Saving...' : 'Save Attendance' }}</span>
          </button>
        </div>
      </div>

      <!-- Controls -->
      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-4 grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Class / Section</label>
          <select
            [(ngModel)]="selectedClassId"
            (ngModelChange)="loadRoster()"
            class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30"
          >
            <option value="">All Classes</option>
            @for (c of classes(); track c.id) {
              <option [value]="c.id">{{ c.className || c.name || ('Class #' + c.id) }} {{ c.sectionName ? '(' + c.sectionName + ')' : '' }}</option>
            }
          </select>
        </div>

        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Date</label>
          <input
            type="date"
            [(ngModel)]="selectedDate"
            (ngModelChange)="loadRoster()"
            class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm font-mono focus:outline-none focus:ring-2 focus:ring-blue-600/30"
          />
        </div>

        <div class="space-y-1">
          <label class="text-xs font-medium text-[var(--muted-foreground)]">Search Student</label>
          <div class="relative">
            <lucide-icon [img]="SearchIcon" class="w-4 h-4 text-[var(--muted-foreground)] absolute left-3 top-3"></lucide-icon>
            <input
              type="text"
              [ngModel]="searchTerm()"
              (ngModelChange)="searchTerm.set($event)"
              placeholder="Search by name or ID..."
              class="w-full h-10 pl-9 pr-3 rounded-lg border border-[var(--border)] bg-transparent text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30"
            />
          </div>
        </div>
      </div>

      <!-- Roster Table -->
      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="bg-[var(--muted)]/60 text-xs uppercase tracking-wider text-[var(--muted-foreground)] border-b border-[var(--border)]">
              <tr>
                <th class="px-4 py-3 font-medium">ID</th>
                <th class="px-4 py-3 font-medium">Student</th>
                <th class="px-4 py-3 font-medium text-right">Status</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-[var(--border)]">
              @for (student of filteredStudents(); track student.id) {
                <tr class="hover:bg-[var(--muted)]/30 transition-colors">
                  <td class="px-4 py-3 font-mono text-xs text-[var(--muted-foreground)]">#{{ student.id }}</td>
                  <td class="px-4 py-3 font-medium">
                    {{ student.name || student.email || ('Student ' + student.id) }}
                  </td>
                  <td class="px-4 py-3">
                    <div class="flex items-center justify-end gap-1.5 flex-wrap">
                      @for (status of statuses; track status) {
                        <button
                          type="button"
                          (click)="setStatus(student.id, status)"
                          class="px-2.5 py-1 rounded-md text-xs font-medium border transition-colors cursor-pointer"
                          [ngClass]="getStatusButtonClass(student.id, status)"
                        >
                          {{ status }}
                        </button>
                      }
                    </div>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="3" class="px-4 py-10 text-center text-sm text-[var(--muted-foreground)]">
                    No students found.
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
export class MarkAttendanceComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  readonly CheckCheckIcon = CheckCheck;
  readonly SaveIcon = Save;
  readonly SearchIcon = Search;

  readonly classes = signal<any[]>([]);
  readonly students = signal<any[]>([]);
  readonly searchTerm = signal('');
  readonly saving = signal(false);
  readonly statusMap = signal<Record<string, AttendanceStatus>>({});

  readonly statuses: AttendanceStatus[] = ['PRESENT', 'ABSENT', 'LATE', 'EXCUSED'];

  selectedClassId = '';
  selectedDate = new Date().toISOString().slice(0, 10);

  readonly filteredStudents = computed(() => {
    const q = this.searchTerm().trim().toLowerCase();
    return this.students().filter((s) => {
      if (this.selectedClassId && String(s.classRoom?.id ?? s.classRoomId ?? '') !== String(this.selectedClassId)) {
        return false;
      }
      if (!q) return true;
      return JSON.stringify(s).toLowerCase().includes(q);
    });
  });

  ngOnInit(): void {
    this.api.getClasses().subscribe({ next: (d) => this.classes.set(d || []), error: () => {} });
    this.loadRoster();
  }

  loadRoster(): void {
    this.api.getStudents().subscribe({
      next: (d) => {
        this.students.set(d || []);
        const nextMap: Record<string, AttendanceStatus> = {};
        for (const s of d || []) {
          nextMap[String(s.id)] = this.statusMap()[String(s.id)] || 'PRESENT';
        }
        this.statusMap.set(nextMap);
      },
      error: () => {},
    });
  }

  setStatus(studentId: number | string, status: AttendanceStatus): void {
    this.statusMap.update((m) => ({ ...m, [String(studentId)]: status }));
  }

  markAllPresent(): void {
    const nextMap: Record<string, AttendanceStatus> = { ...this.statusMap() };
    for (const s of this.filteredStudents()) {
      nextMap[String(s.id)] = 'PRESENT';
    }
    this.statusMap.set(nextMap);
    this.toast.show('Marked visible students Present');
  }

  saveAttendance(): void {
    const list = this.filteredStudents();
    if (!list.length) {
      this.toast.show('No students to mark');
      return;
    }
    this.saving.set(true);
    const records: AttendanceMarkPayload[] = list.map((s) => ({
      studentId: Number(s.id),
      attendanceDate: this.selectedDate,
      status: this.statusMap()[String(s.id)] || 'PRESENT',
    }));

    this.api.markAttendanceBatch(records).subscribe({
      next: () => {
        this.saving.set(false);
        this.toast.success('Attendance saved', `Recorded for ${records.length} students`);
      },
      error: (err) => {
        this.saving.set(false);
        this.toast.error('Failed to save attendance', err?.error?.message || 'Check permissions or backend');
      },
    });
  }

  getStatusButtonClass(studentId: number | string, status: AttendanceStatus): string {
    const active = this.statusMap()[String(studentId)] === status;
    if (!active) {
      return 'border-[var(--border)] text-[var(--muted-foreground)] hover:bg-[var(--muted)]';
    }
    switch (status) {
      case 'PRESENT':
        return 'border-emerald-600 bg-emerald-600 text-white';
      case 'ABSENT':
        return 'border-red-600 bg-red-600 text-white';
      case 'LATE':
        return 'border-amber-500 bg-amber-500 text-white';
      case 'EXCUSED':
        return 'border-blue-600 bg-blue-600 text-white';
    }
  }
}
