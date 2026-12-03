import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { LucideAngularModule, Plus, Search, Trash2, X } from 'lucide-angular';
import { ApiService } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';

type EntityType = 'classes' | 'students' | 'teachers';

@Component({
  selector: 'app-directory',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 class="text-2xl font-semibold tracking-tight capitalize">{{ entityType() }}</h1>
          <p class="text-sm text-[var(--muted-foreground)]">Manage {{ entityType() }} records</p>
        </div>
        <button
          type="button"
          (click)="modalOpen.set(true)"
          class="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium transition-colors cursor-pointer"
        >
          <lucide-icon [img]="PlusIcon" class="w-4 h-4"></lucide-icon>
          <span>Add {{ singularLabel() }}</span>
        </button>
      </div>

      <div class="relative max-w-sm">
        <lucide-icon [img]="SearchIcon" class="w-4 h-4 text-[var(--muted-foreground)] absolute left-3 top-3"></lucide-icon>
        <input
          type="text"
          [ngModel]="search()"
          (ngModelChange)="search.set($event)"
          placeholder="Search..."
          class="w-full h-10 pl-9 pr-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/30"
        />
      </div>

      <div class="rounded-xl border border-[var(--border)] bg-[var(--card)] overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="bg-[var(--muted)]/60 text-xs uppercase tracking-wider text-[var(--muted-foreground)] border-b border-[var(--border)]">
              <tr>
                <th class="px-4 py-3 font-medium">ID</th>
                <th class="px-4 py-3 font-medium">Name</th>
                <th class="px-4 py-3 font-medium">Details</th>
                <th class="px-4 py-3 font-medium text-right">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-[var(--border)]">
              @for (item of filteredItems(); track item.id) {
                <tr class="hover:bg-[var(--muted)]/30">
                  <td class="px-4 py-3 font-mono text-xs text-[var(--muted-foreground)]">#{{ item.id }}</td>
                  <td class="px-4 py-3 font-medium">{{ item.className || item.name || item.fullName || '—' }}</td>
                  <td class="px-4 py-3 text-[var(--muted-foreground)]">
                    {{ item.sectionName || item.email || item.subject || '—' }}
                  </td>
                  <td class="px-4 py-3 text-right">
                    <button
                      type="button"
                      (click)="deleteItem(item.id)"
                      class="p-1.5 rounded-md text-[var(--muted-foreground)] hover:text-red-600 hover:bg-red-500/10 cursor-pointer"
                      title="Delete"
                    >
                      <lucide-icon [img]="Trash2Icon" class="w-4 h-4"></lucide-icon>
                    </button>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="4" class="px-4 py-10 text-center text-sm text-[var(--muted-foreground)]">
                    No {{ entityType() }} found.
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>

      <!-- Create Modal -->
      @if (modalOpen()) {
        <div class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 backdrop-blur-xs p-4">
          <div class="w-full max-w-md rounded-xl border border-[var(--border)] bg-[var(--card)] p-6 shadow-xl space-y-4">
            <div class="flex items-center justify-between">
              <h2 class="text-lg font-semibold">Add {{ singularLabel() }}</h2>
              <button type="button" (click)="modalOpen.set(false)" class="text-[var(--muted-foreground)] hover:text-[var(--foreground)]">
                <lucide-icon [img]="XIcon" class="w-4 h-4"></lucide-icon>
              </button>
            </div>
            <form (ngSubmit)="createItem()" class="space-y-4">
              <div class="space-y-1.5">
                <label class="text-sm font-medium">{{ entityType() === 'classes' ? 'Class Name' : 'Full Name' }}</label>
                <input
                  type="text"
                  [(ngModel)]="newName"
                  name="newName"
                  required
                  class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm"
                />
              </div>

              @if (entityType() === 'classes') {
                <div class="space-y-1.5">
                  <label class="text-sm font-medium">Section Name</label>
                  <input
                    type="text"
                    [(ngModel)]="newSection"
                    name="newSection"
                    required
                    placeholder="e.g. A"
                    class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm"
                  />
                </div>
              } @else {
                <div class="space-y-1.5">
                  <label class="text-sm font-medium">Email</label>
                  <input
                    type="email"
                    [(ngModel)]="newEmail"
                    name="newEmail"
                    required
                    class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm"
                  />
                </div>
              }

              @if (entityType() === 'students') {
                <div class="space-y-1.5">
                  <label class="text-sm font-medium">Password</label>
                  <input
                    type="password"
                    [(ngModel)]="newPassword"
                    name="newPassword"
                    required
                    minlength="8"
                    class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm"
                  />
                </div>
              }

              @if (entityType() === 'teachers') {
                <div class="grid grid-cols-2 gap-3">
                  <div class="space-y-1.5">
                    <label class="text-sm font-medium">Phone</label>
                    <input
                      type="text"
                      [(ngModel)]="newPhone"
                      name="newPhone"
                      required
                      class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm"
                    />
                  </div>
                  <div class="space-y-1.5">
                    <label class="text-sm font-medium">Subject</label>
                    <input
                      type="text"
                      [(ngModel)]="newSubject"
                      name="newSubject"
                      required
                      class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-transparent text-sm"
                    />
                  </div>
                </div>
              }

              <div class="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  (click)="modalOpen.set(false)"
                  class="px-4 py-2 rounded-lg border border-[var(--border)] text-sm font-medium"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  class="px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium"
                >
                  Save
                </button>
              </div>
            </form>
          </div>
        </div>
      }
    </div>
  `,
})
export class DirectoryComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  readonly PlusIcon = Plus;
  readonly SearchIcon = Search;
  readonly Trash2Icon = Trash2;
  readonly XIcon = X;

  readonly entityType = signal<EntityType>('students');
  readonly items = signal<any[]>([]);
  readonly search = signal('');
  readonly modalOpen = signal(false);

  newName = '';
  newSection = 'A';
  newEmail = '';
  newPassword = '';
  newPhone = '';
  newSubject = '';

  readonly singularLabel = computed(() => {
    const t = this.entityType();
    return t === 'classes' ? 'Class' : t === 'students' ? 'Student' : 'Teacher';
  });

  readonly filteredItems = computed(() => {
    const q = this.search().trim().toLowerCase();
    if (!q) return this.items();
    return this.items().filter((i) => JSON.stringify(i).toLowerCase().includes(q));
  });

  ngOnInit(): void {
    this.route.data.subscribe((data) => {
      this.entityType.set((data['entityType'] as EntityType) || 'students');
      this.loadItems();
    });
  }

  loadItems(): void {
    const type = this.entityType();
    const obs$ =
      type === 'classes'
        ? this.api.getClasses()
        : type === 'teachers'
          ? this.api.getTeachers()
          : this.api.getStudents();

    obs$.subscribe({ next: (d) => this.items.set(d || []), error: () => this.items.set([]) });
  }

  createItem(): void {
    const type = this.entityType();
    const obs$ =
      type === 'classes'
        ? this.api.createClass({ className: this.newName, sectionName: this.newSection })
        : type === 'teachers'
          ? this.api.createTeacher({
              name: this.newName,
              email: this.newEmail,
              phone: this.newPhone,
              subject: this.newSubject,
              experience: 1,
            })
          : this.api.createStudent({
              name: this.newName,
              email: this.newEmail,
              password: this.newPassword,
            });

    obs$.subscribe({
      next: () => {
        this.toast.success(`${this.singularLabel()} created`);
        this.modalOpen.set(false);
        this.newName = '';
        this.newEmail = '';
        this.newPassword = '';
        this.newPhone = '';
        this.newSubject = '';
        this.loadItems();
      },
      error: (err) => this.toast.error('Create failed', err?.error?.message || 'Check input'),
    });
  }

  deleteItem(id: number | string): void {
    const type = this.entityType();
    const obs$ =
      type === 'classes'
        ? this.api.deleteClass(id)
        : type === 'teachers'
          ? this.api.deleteTeacher(id)
          : this.api.deleteStudent(id);

    obs$.subscribe({
      next: () => {
        this.toast.success(`${this.singularLabel()} deleted`);
        this.loadItems();
      },
      error: () => this.toast.error('Delete failed'),
    });
  }
}
