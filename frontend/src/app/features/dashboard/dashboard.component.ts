import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import {
  LucideAngularModule,
  ClipboardCheck,
  BarChart3,
  BookOpen,
  GraduationCap,
  Users,
  CheckCircle2,
  ArrowRight,
} from 'lucide-angular';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, LucideAngularModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 class="text-2xl font-semibold tracking-tight">Dashboard</h1>
          <p class="text-sm text-[var(--muted-foreground)]">
            Welcome back, {{ auth.user()?.name || auth.user()?.email }}
          </p>
        </div>
        <div class="flex items-center gap-2">
          <a
            routerLink="/attendance"
            class="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium transition-colors"
          >
            <lucide-icon [img]="ClipboardCheckIcon" class="w-4 h-4"></lucide-icon>
            <span>Mark Attendance</span>
          </a>
          <a
            routerLink="/reports"
            class="inline-flex items-center gap-2 px-4 py-2 rounded-lg border border-[var(--border)] bg-[var(--card)] hover:bg-[var(--muted)] text-sm font-medium transition-colors"
          >
            <lucide-icon [img]="BarChart3Icon" class="w-4 h-4"></lucide-icon>
            <span>Reports</span>
          </a>
        </div>
      </div>

      <!-- KPI Cards -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 space-y-2">
          <div class="flex items-center justify-between text-[var(--muted-foreground)]">
            <span class="text-xs font-medium uppercase tracking-wider">Total Classes</span>
            <lucide-icon [img]="BookOpenIcon" class="w-4 h-4"></lucide-icon>
          </div>
          <p class="text-3xl font-semibold font-mono">{{ classCount() }}</p>
        </div>

        <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 space-y-2">
          <div class="flex items-center justify-between text-[var(--muted-foreground)]">
            <span class="text-xs font-medium uppercase tracking-wider">Total Students</span>
            <lucide-icon [img]="GraduationCapIcon" class="w-4 h-4"></lucide-icon>
          </div>
          <p class="text-3xl font-semibold font-mono">{{ studentCount() }}</p>
        </div>

        <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 space-y-2">
          <div class="flex items-center justify-between text-[var(--muted-foreground)]">
            <span class="text-xs font-medium uppercase tracking-wider">Total Teachers</span>
            <lucide-icon [img]="UsersIcon" class="w-4 h-4"></lucide-icon>
          </div>
          <p class="text-3xl font-semibold font-mono">{{ teacherCount() }}</p>
        </div>

        <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 space-y-2">
          <div class="flex items-center justify-between text-emerald-600">
            <span class="text-xs font-medium uppercase tracking-wider">System Status</span>
            <lucide-icon [img]="CheckCircle2Icon" class="w-4 h-4"></lucide-icon>
          </div>
          <p class="text-xl font-semibold">Active</p>
        </div>
      </div>

      <!-- Quick Links -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <a
          routerLink="/attendance"
          class="group rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 hover:border-blue-600/50 transition-colors flex items-center justify-between"
        >
          <div>
            <h3 class="font-medium">Daily Attendance</h3>
            <p class="text-xs text-[var(--muted-foreground)] mt-1">Mark Present, Absent, Late, or Excused</p>
          </div>
          <lucide-icon [img]="ArrowRightIcon" class="w-4 h-4 text-[var(--muted-foreground)] group-hover:translate-x-0.5 transition-transform"></lucide-icon>
        </a>

        <a
          routerLink="/students"
          class="group rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 hover:border-blue-600/50 transition-colors flex items-center justify-between"
        >
          <div>
            <h3 class="font-medium">Student Directory</h3>
            <p class="text-xs text-[var(--muted-foreground)] mt-1">Manage enrolled students & rosters</p>
          </div>
          <lucide-icon [img]="ArrowRightIcon" class="w-4 h-4 text-[var(--muted-foreground)] group-hover:translate-x-0.5 transition-transform"></lucide-icon>
        </a>

        <a
          routerLink="/reports"
          class="group rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 hover:border-blue-600/50 transition-colors flex items-center justify-between"
        >
          <div>
            <h3 class="font-medium">Attendance Reports</h3>
            <p class="text-xs text-[var(--muted-foreground)] mt-1">Filter summaries & export CSV</p>
          </div>
          <lucide-icon [img]="ArrowRightIcon" class="w-4 h-4 text-[var(--muted-foreground)] group-hover:translate-x-0.5 transition-transform"></lucide-icon>
        </a>
      </div>
    </div>
  `,
})
export class DashboardComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);

  readonly classCount = signal<number | string>('—');
  readonly studentCount = signal<number | string>('—');
  readonly teacherCount = signal<number | string>('—');

  readonly ClipboardCheckIcon = ClipboardCheck;
  readonly BarChart3Icon = BarChart3;
  readonly BookOpenIcon = BookOpen;
  readonly GraduationCapIcon = GraduationCap;
  readonly UsersIcon = Users;
  readonly CheckCircle2Icon = CheckCircle2;
  readonly ArrowRightIcon = ArrowRight;

  ngOnInit(): void {
    this.api.getClasses().subscribe({ next: (d) => this.classCount.set(d?.length ?? 0), error: () => {} });
    this.api.getStudents().subscribe({ next: (d) => this.studentCount.set(d?.length ?? 0), error: () => {} });
    this.api.getTeachers().subscribe({ next: (d) => this.teacherCount.set(d?.length ?? 0), error: () => {} });
  }
}
