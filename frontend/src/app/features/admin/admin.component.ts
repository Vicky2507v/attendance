import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule, KeyRound, ShieldCheck } from 'lucide-angular';
import { ApiService } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  template: `
    <div class="space-y-6">
      <div class="flex items-center gap-3">
        <div class="h-10 w-10 rounded-lg bg-blue-600/10 text-blue-600 flex items-center justify-center">
          <lucide-icon [img]="ShieldCheckIcon" class="w-5 h-5"></lucide-icon>
        </div>
        <div>
          <h1 class="text-2xl font-semibold tracking-tight">Admin Console</h1>
          <p class="text-sm text-[var(--muted-foreground)]">Issue invitation codes and view system users</p>
        </div>
      </div>

      <!-- Generate Invitation Card -->
      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] p-5 space-y-4">
        <div class="flex items-center gap-2 font-medium">
          <lucide-icon [img]="KeyRoundIcon" class="w-4 h-4 text-blue-600"></lucide-icon>
          <span>Generate Invitation Code</span>
        </div>

        <form (ngSubmit)="generateInvitation()" class="grid grid-cols-1 sm:grid-cols-4 gap-3 items-end">
          <div class="space-y-1">
            <label class="text-xs font-medium text-[var(--muted-foreground)]">Role</label>
            <select
              [(ngModel)]="inviteRole"
              name="inviteRole"
              class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm"
            >
              <option value="STUDENT">STUDENT</option>
              <option value="TEACHER">TEACHER</option>
            </select>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-[var(--muted-foreground)]">
              {{ inviteRole === 'STUDENT' ? 'Student ID' : 'Teacher ID' }}
            </label>
            <input
              type="number"
              [(ngModel)]="targetId"
              name="targetId"
              required
              min="1"
              placeholder="e.g. 1"
              class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm font-mono"
            />
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-[var(--muted-foreground)]">Expires (hours)</label>
            <input
              type="number"
              [(ngModel)]="expiresInHours"
              name="expiresInHours"
              min="1"
              class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm font-mono"
            />
          </div>
          <button
            type="submit"
            class="h-10 px-4 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium cursor-pointer"
          >
            Generate Code
          </button>
        </form>

        @if (generatedInvite()) {
          <div class="rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-3 text-sm space-y-1">
            <p class="font-medium text-emerald-700 dark:text-emerald-400">Invitation Created</p>
            <p class="font-mono text-xs">Code: {{ generatedInvite().invitationCode }}</p>
            <p class="text-xs text-[var(--muted-foreground)]">Email: {{ generatedInvite().email }} ({{ generatedInvite().role }})</p>
          </div>
        }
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
  private readonly toast = inject(ToastService);

  readonly users = signal<any[]>([]);
  readonly generatedInvite = signal<any>(null);
  readonly ShieldCheckIcon = ShieldCheck;
  readonly KeyRoundIcon = KeyRound;

  inviteRole: 'STUDENT' | 'TEACHER' = 'STUDENT';
  targetId: number | null = 1;
  expiresInHours = 168;

  ngOnInit(): void {
    this.api.getAdminUsers().subscribe({ next: (d) => this.users.set(d || []), error: () => {} });
  }

  generateInvitation(): void {
    if (!this.targetId) return;
    const payload =
      this.inviteRole === 'STUDENT'
        ? { role: 'STUDENT', studentId: Number(this.targetId), expiresInHours: this.expiresInHours }
        : { role: 'TEACHER', teacherId: Number(this.targetId), expiresInHours: this.expiresInHours };

    this.api.createInvitation(payload).subscribe({
      next: (res) => {
        this.generatedInvite.set(res);
        this.toast.success('Invitation generated', res.invitationCode);
      },
      error: (err) => this.toast.error('Failed', err?.error?.message || 'Check ID'),
    });
  }
}
