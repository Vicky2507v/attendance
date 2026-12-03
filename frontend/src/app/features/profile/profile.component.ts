import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LucideAngularModule, UserCircle, Mail, Shield } from 'lucide-angular';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  template: `
    <div class="space-y-6 max-w-2xl">
      <div>
        <h1 class="text-2xl font-semibold tracking-tight">Profile</h1>
        <p class="text-sm text-[var(--muted-foreground)]">Your account details and linked role</p>
      </div>

      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-6 space-y-5">
        <div class="flex items-center gap-4">
          <div class="h-14 w-14 rounded-full bg-blue-600/10 text-blue-600 flex items-center justify-center">
            <lucide-icon [img]="UserCircleIcon" class="w-8 h-8"></lucide-icon>
          </div>
          <div>
            <h2 class="text-lg font-semibold">{{ profile()?.name || auth.user()?.name || 'User' }}</h2>
            <p class="text-sm text-[var(--muted-foreground)]">{{ profile()?.email || auth.user()?.email }}</p>
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-4 border-t border-[var(--border)]">
          <div class="flex items-center gap-3 p-3 rounded-lg bg-[var(--muted)]/50">
            <lucide-icon [img]="MailIcon" class="w-4 h-4 text-[var(--muted-foreground)]"></lucide-icon>
            <div>
              <p class="text-xs text-[var(--muted-foreground)]">Email</p>
              <p class="text-sm font-medium">{{ profile()?.email || auth.user()?.email }}</p>
            </div>
          </div>

          <div class="flex items-center gap-3 p-3 rounded-lg bg-[var(--muted)]/50">
            <lucide-icon [img]="ShieldIcon" class="w-4 h-4 text-[var(--muted-foreground)]"></lucide-icon>
            <div>
              <p class="text-xs text-[var(--muted-foreground)]">Role</p>
              <p class="text-sm font-mono font-medium">{{ auth.userRole() }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
})
export class ProfileComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);

  readonly profile = signal<any>(null);
  readonly UserCircleIcon = UserCircle;
  readonly MailIcon = Mail;
  readonly ShieldIcon = Shield;

  ngOnInit(): void {
    this.api.getProfile().subscribe({
      next: (data) => this.profile.set(data),
      error: () => {},
    });
  }
}
