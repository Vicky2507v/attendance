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
            {{ isRegister() ? 'Register to access the attendance portal' : 'Enter your credentials to continue' }}
          </p>
        </div>

        @if (errorMsg()) {
          <div class="rounded-lg border border-red-500/30 bg-red-500/10 px-3.5 py-2.5 text-sm text-red-600 dark:text-red-400 flex items-center gap-2">
            <lucide-icon [img]="AlertCircleIcon" class="w-4 h-4 shrink-0"></lucide-icon>
            <span>{{ errorMsg() }}</span>
          </div>
        }

        <form (ngSubmit)="onSubmit()" class="space-y-4">
          @if (isRegister()) {
            <div class="space-y-1.5">
              <label class="text-sm font-medium">Full Name</label>
              <input
                type="text"
                [(ngModel)]="name"
                name="name"
                required
                placeholder="Jane Doe"
                class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30 focus:border-blue-600"
              />
            </div>
          }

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
              placeholder="••••••••"
              class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30 focus:border-blue-600"
            />
          </div>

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
            (click)="isRegister.set(!isRegister()); errorMsg.set(null)"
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

  name = '';
  email = '';
  password = '';

  onSubmit(): void {
    this.errorMsg.set(null);
    this.loading.set(true);

    const req$ = this.isRegister()
      ? this.auth.register({ name: this.name, email: this.email, password: this.password })
      : this.auth.login({ email: this.email, password: this.password });

    req$.subscribe({
      next: () => {
        this.loading.set(false);
        this.toast.success(this.isRegister() ? 'Account created' : 'Welcome back');
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMsg.set(err?.error?.message || 'Authentication failed. Please check your credentials.');
      },
    });
  }
}
