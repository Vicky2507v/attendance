import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import {
  LucideAngularModule,
  LayoutDashboard,
  ClipboardCheck,
  BarChart3,
  BookOpen,
  GraduationCap,
  Users,
  ShieldCheck,
  UserCircle,
  LogOut,
  Menu,
  X,
  Sun,
  Moon,
  CalendarCheck2,
} from 'lucide-angular';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';

interface NavItem {
  label: string;
  route: string;
  icon: any;
  roles?: string[];
}

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, LucideAngularModule],
  template: `
    <div class="min-h-screen flex bg-[var(--background)] text-[var(--foreground)]">
      <!-- Mobile backdrop -->
      @if (mobileOpen()) {
        <div
          class="fixed inset-0 z-30 bg-slate-950/50 backdrop-blur-xs lg:hidden"
          (click)="mobileOpen.set(false)"
        ></div>
      }

      <!-- Sidebar -->
      <aside
        class="fixed inset-y-0 left-0 z-40 w-64 flex flex-col border-r border-[var(--border)] bg-[var(--card)] transition-transform duration-200 lg:static lg:translate-x-0"
        [class.-translate-x-full]="!mobileOpen()"
        [class.translate-x-0]="mobileOpen()"
      >
        <div class="h-16 px-5 flex items-center justify-between border-b border-[var(--border)]">
          <a routerLink="/dashboard" class="flex items-center gap-2.5 font-semibold tracking-tight">
            <div class="h-8 w-8 rounded-lg bg-blue-600 text-white flex items-center justify-center shadow-xs">
              <lucide-icon [img]="CalendarCheck2Icon" class="w-4 h-4"></lucide-icon>
            </div>
            <span class="text-base">AttendFlow</span>
          </a>
          <button
            type="button"
            class="lg:hidden p-1.5 rounded-md text-[var(--muted-foreground)] hover:bg-[var(--muted)]"
            (click)="mobileOpen.set(false)"
            aria-label="Close navigation"
          >
            <lucide-icon [img]="XIcon" class="w-4 h-4"></lucide-icon>
          </button>
        </div>

        <nav class="flex-1 p-3 space-y-1 overflow-y-auto">
          @for (item of visibleNavItems(); track item.route) {
            <a
              [routerLink]="item.route"
              routerLinkActive="bg-blue-600/10 text-blue-600 dark:text-blue-400 font-medium"
              (click)="mobileOpen.set(false)"
              class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm text-[var(--muted-foreground)] hover:bg-[var(--muted)] hover:text-[var(--foreground)] transition-colors"
            >
              <lucide-icon [img]="item.icon" class="w-4 h-4 shrink-0"></lucide-icon>
              <span>{{ item.label }}</span>
            </a>
          }
        </nav>

        <div class="p-3 border-t border-[var(--border)] space-y-2">
          <div class="px-3 py-2 rounded-lg bg-[var(--muted)]/60 flex items-center justify-between gap-2">
            <div class="min-w-0">
              <p class="text-xs font-medium truncate">{{ auth.user()?.name || auth.user()?.email }}</p>
              <p class="text-[11px] font-mono uppercase tracking-wider text-[var(--muted-foreground)]">
                {{ auth.userRole() }}
              </p>
            </div>
            <button
              type="button"
              (click)="auth.logout()"
              class="p-1.5 rounded-md text-[var(--muted-foreground)] hover:text-red-600 hover:bg-red-500/10 transition-colors"
              title="Sign out"
            >
              <lucide-icon [img]="LogOutIcon" class="w-4 h-4"></lucide-icon>
            </button>
          </div>
        </div>
      </aside>

      <!-- Main content -->
      <div class="flex-1 flex flex-col min-w-0">
        <header class="h-16 px-4 sm:px-6 border-b border-[var(--border)] bg-[var(--card)]/80 backdrop-blur-xs flex items-center justify-between sticky top-0 z-20">
          <div class="flex items-center gap-3">
            <button
              type="button"
              class="lg:hidden p-2 rounded-md border border-[var(--border)] hover:bg-[var(--muted)]"
              (click)="mobileOpen.set(true)"
              aria-label="Open navigation"
            >
              <lucide-icon [img]="MenuIcon" class="w-4 h-4"></lucide-icon>
            </button>
            <div class="hidden sm:flex items-center gap-2 text-xs text-[var(--muted-foreground)] font-mono">
              <span class="inline-block h-2 w-2 rounded-full bg-emerald-500"></span>
              <span>{{ todayLabel }}</span>
            </div>
          </div>

          <div class="flex items-center gap-2">
            <button
              type="button"
              (click)="toggleTheme()"
              class="p-2 rounded-lg border border-[var(--border)] hover:bg-[var(--muted)] text-[var(--muted-foreground)] transition-colors"
              title="Toggle theme"
            >
              <lucide-icon [img]="isDark() ? SunIcon : MoonIcon" class="w-4 h-4"></lucide-icon>
            </button>
            <a
              routerLink="/profile"
              class="inline-flex items-center gap-2 px-3 py-1.5 rounded-lg border border-[var(--border)] hover:bg-[var(--muted)] text-xs font-medium transition-colors"
            >
              <lucide-icon [img]="UserCircleIcon" class="w-4 h-4"></lucide-icon>
              <span class="hidden sm:inline">Profile</span>
            </a>
          </div>
        </header>

        <main class="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto">
          <router-outlet></router-outlet>
        </main>
      </div>

      <!-- Toast Container -->
      <div class="fixed bottom-4 right-4 z-50 flex flex-col gap-2 max-w-sm w-full pointer-events-none px-4 sm:px-0">
        @for (toast of toastService.toasts(); track toast.id) {
          <div
            class="pointer-events-auto rounded-lg border p-4 shadow-lg bg-[var(--card)] border-[var(--border)] flex items-start justify-between gap-3"
            [ngClass]="{
              'border-emerald-500/40': toast.variant === 'success',
              'border-red-500/40': toast.variant === 'error'
            }"
          >
            <div class="space-y-0.5">
              <p class="text-sm font-medium">{{ toast.title }}</p>
              @if (toast.description) {
                <p class="text-xs text-[var(--muted-foreground)]">{{ toast.description }}</p>
              }
            </div>
            <button
              type="button"
              (click)="toastService.dismiss(toast.id)"
              class="text-[var(--muted-foreground)] hover:text-[var(--foreground)]"
            >
              <lucide-icon [img]="XIcon" class="w-3.5 h-3.5"></lucide-icon>
            </button>
          </div>
        }
      </div>
    </div>
  `,
})
export class MainLayoutComponent {
  readonly auth = inject(AuthService);
  readonly toastService = inject(ToastService);

  readonly mobileOpen = signal(false);
  readonly isDark = signal(false);

  readonly CalendarCheck2Icon = CalendarCheck2;
  readonly MenuIcon = Menu;
  readonly XIcon = X;
  readonly LogOutIcon = LogOut;
  readonly SunIcon = Sun;
  readonly MoonIcon = Moon;
  readonly UserCircleIcon = UserCircle;

  readonly todayLabel = new Date().toLocaleDateString('en-US', {
    weekday: 'short',
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  });

  private readonly navItems: NavItem[] = [
    { label: 'Dashboard', route: '/dashboard', icon: LayoutDashboard },
    { label: 'Mark Attendance', route: '/attendance', icon: ClipboardCheck },
    { label: 'Reports', route: '/reports', icon: BarChart3 },
    { label: 'Classes', route: '/classes', icon: BookOpen },
    { label: 'Students', route: '/students', icon: GraduationCap },
    { label: 'Teachers', route: '/teachers', icon: Users },
    { label: 'Admin', route: '/admin', icon: ShieldCheck, roles: ['ADMIN'] },
  ];

  visibleNavItems(): NavItem[] {
    const role = this.auth.userRole();
    return this.navItems.filter((item) => !item.roles || item.roles.includes(role));
  }

  toggleTheme(): void {
    const next = !this.isDark();
    this.isDark.set(next);
    document.documentElement.classList.toggle('dark', next);
  }
}
