import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LucideAngularModule, ShieldCheck } from 'lucide-angular';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  template: `
    <div class="space-y-6">
      <div class="flex items-center gap-3">
        <div class="h-10 w-10 rounded-lg bg-blue-600/10 text-blue-600 flex items-center justify-center">
          <lucide-icon [img]="ShieldCheckIcon" class="w-5 h-5"></lucide-icon>
        </div>
        <div>
          <h1 class="text-2xl font-semibold tracking-tight">Admin Console</h1>
          <p class="text-sm text-[var(--muted-foreground)]">System users and role assignments</p>
        </div>
      </div>

      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] overflow-hidden">
        <table class="w-full text-sm text-left">
          <thead class="bg-[var(--muted)]/60 text-xs uppercase tracking-wider text-[var(--muted-foreground)] border-b border-[var(--border)]">
            <tr>
              <th class="px-4 py-3 font-medium">ID</th>
              <th class="px-4 py-3 font-medium">Email</th>
              <th class="px-4 py-3 font-medium">Role</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-[var(--border)]">
            @for (u of users(); track u.id) {
              <tr class="hover:bg-[var(--muted)]/30">
                <td class="px-4 py-3 font-mono text-xs text-[var(--muted-foreground)]">#{{ u.id }}</td>
                <td class="px-4 py-3 font-medium">{{ u.email }}</td>
                <td class="px-4 py-3">
                  <span class="px-2 py-0.5 rounded-md text-xs font-mono bg-[var(--muted)]">{{ u.role }}</span>
                </td>
              </tr>
            } @empty {
              <tr>
                <td colspan="3" class="px-4 py-10 text-center text-sm text-[var(--muted-foreground)]">
                  No users returned.
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `,
})
export class AdminComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly users = signal<any[]>([]);
  readonly ShieldCheckIcon = ShieldCheck;

  ngOnInit(): void {
    this.api.getAdminUsers().subscribe({ next: (d) => this.users.set(d || []), error: () => {} });
  }
}
