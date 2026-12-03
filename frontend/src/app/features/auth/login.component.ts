import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { LucideAngularModule, CalendarCheck2, Loader2, AlertCircle } from 'lucide-angular';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  template: `
    <div class="min-h-screen flex items-center justify-center bg-[var(--background)] px-4 py-12">
      <div class="w-full max-w-md rounded-xl border border-[var(--border)] bg-[var(--card)] p-6 sm:p-8 shadow-sm space-y-6">
        <div class="flex flex-col items-center text-center space-y-2">
          <div class="h-11 w-11 rounded-xl bg-blue-600 text-white flex items-center justify-center shadow-xs">
            <lucide-icon [img]="CalendarCheck2Icon" class="w-6 h-6"></lucide-icon>
          </div>
          <h1 class="text-2xl font-semibold tracking-tight">
            {{ isRegister() ? 'Create an account' : 'Sign in to AttendFlow' }}
          </h1>
          <p class="text-sm text-[var(--muted-foreground)]">
            {{ isRegister() ? 'Register with your invitation code' : 'Enter your credentials to continue' }}
          </p>
        </div>

        @if (errorMsg()) {
          <div class="rounded-lg border border-red-500/30 bg-red-500/10 px-3.5 py-2.5 text-sm text-red-600 dark:text-red-400 space-y-1">
            <div class="flex items-center gap-2 font-medium">
              <lucide-icon [img]="AlertCircleIcon" class="w-4 h-4 shrink-0"></lucide-icon>
              <span>{{ errorMsg() }}</span>
            </div>
            @if (fieldErrorList().length) {
              <ul class="list-disc list-inside text-xs space-y-0.5 pl-1">
                @for (fe of fieldErrorList(); track fe) {
                  <li>{{ fe }}</li>
                }
              </ul>
            }
          </div>
        }

        <form (ngSubmit)="onSubmit()" class="space-y-4">
          <div class="space-y-1.5">
            <label class="text-sm font-medium">Email</label>
            <input
              type="email"
              [(ngModel)]="email"
              name="email"
              required
              placeholder="name@school.edu"
              class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30 focus:border-blue-600"
            />
          </div>

          <div class="space-y-1.5">
            <label class="text-sm font-medium">Password</label>
            <input
              type="password"
              [(ngModel)]="password"
              name="password"
              required
              [minlength]="isRegister() ? 8 : 1"
              placeholder="••••••••"
              class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30 focus:border-blue-600"
            />
            @if (isRegister()) {
              <p class="text-[11px] text-[var(--muted-foreground)]">Must be at least 8 characters.</p>
            }
          </div>

          @if (isRegister()) {
            <div class="grid grid-cols-2 gap-3">
              <div class="space-y-1.5">
                <label class="text-sm font-medium">Role</label>
                <select
                  [(ngModel)]="role"
                  name="role"
                  required
                  class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30"
                >
                  <option value="STUDENT">STUDENT</option>
                  <option value="TEACHER">TEACHER</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>

              <div class="space-y-1.5">
                <label class="text-sm font-medium">Invitation Code</label>
                <input
                  type="text"
                  [(ngModel)]="invitationCode"
                  name="invitationCode"
                  required
                  placeholder="INV-XXXX"
                  class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm font-mono focus:outline-none focus:ring-2 focus:ring-blue-600/30"
                />
              </div>
            </div>

            @if (role === 'STUDENT') {
              <div class="space-y-1.5">
                <label class="text-sm font-medium">Student ID (optional)</label>
                <input
                  type="number"
                  [(ngModel)]="studentId"
                  name="studentId"
                  min="1"
                  placeholder="e.g. 1"
                  class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm font-mono"
                />
              </div>
            }

            @if (role === 'TEACHER') {
              <div class="space-y-1.5">
                <label class="text-sm font-medium">Teacher ID (optional)</label>
                <input
                  type="number"
                  [(ngModel)]="teacherId"
                  name="teacherId"
                  min="1"
                  placeholder="e.g. 1"
                  class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm font-mono"
                />
              </div>
            }
          }

          <button
            type="submit"
            [disabled]="loading()"
            class="w-full h-10 rounded-lg bg-blue-600 hover:bg-blue-700 disabled:opacity-60 text-white text-sm font-medium inline-flex items-center justify-center gap-2 transition-colors cursor-pointer"
          >
            @if (loading()) {
              <lucide-icon [img]="Loader2Icon" class="w-4 h-4 animate-spin"></lucide-icon>
            }
            <span>{{ isRegister() ? 'Create Account' : 'Sign In' }}</span>
          </button>
        </form>

        <div class="text-center text-sm text-[var(--muted-foreground)]">
          {{ isRegister() ? 'Already have an account?' : "Don't have an account?" }}
          <button
            type="button"
            (click)="isRegister.set(!isRegister()); errorMsg.set(null); fieldErrorList.set([])"
            class="text-blue-600 hover:underline font-medium ml-1 cursor-pointer"
          >
            {{ isRegister() ? 'Sign in' : 'Register' }}
          </button>
        </div>
      </div>
    </div>
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly CalendarCheck2Icon = CalendarCheck2;
  readonly Loader2Icon = Loader2;
  readonly AlertCircleIcon = AlertCircle;

  readonly isRegister = signal(false);
  readonly loading = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly fieldErrorList = signal<string[]>([]);

  email = '';
  password = '';
  role: 'ADMIN' | 'TEACHER' | 'STUDENT' = 'STUDENT';
  invitationCode = '';
  studentId: number | null = null;
  teacherId: number | null = null;

  onSubmit(): void {
    this.errorMsg.set(null);
    this.fieldErrorList.set([]);
    this.loading.set(true);

    const req$ = this.isRegister()
      ? this.auth.register({
          email: this.email,
          password: this.password,
          role: this.role,
          invitationCode: this.invitationCode,
          studentId: this.role === 'STUDENT' && this.studentId ? Number(this.studentId) : null,
          teacherId: this.role === 'TEACHER' && this.teacherId ? Number(this.teacherId) : null,
        })
      : this.auth.login({ email: this.email, password: this.password });

    req$.subscribe({
      next: () => {
        this.loading.set(false);
        this.toast.success(this.isRegister() ? 'Account created' : 'Welcome back');
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.loading.set(false);
        const body = err?.error;
        this.errorMsg.set(body?.message || 'Authentication failed. Please check your credentials.');
        if (body?.fieldErrors && typeof body.fieldErrors === 'object') {
          this.fieldErrorList.set(Object.entries(body.fieldErrors).map(([k, v]) => `${k}: ${v}`));
        }
      },
    });
  }
}
