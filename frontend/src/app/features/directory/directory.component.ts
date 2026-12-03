import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { LucideAngularModule, Pencil, Plus, Search, Trash2, X } from 'lucide-angular';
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
          <p class="text-sm text-[var(--muted-foreground)]">Create, edit, and manage {{ entityType() }} records</p>
        </div>
        <button
          type="button"
          (click)="openCreateModal()"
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
                  <td class="px-4 py-3 font-medium">{{ item.className || item.name || '—' }}</td>
                  <td class="px-4 py-3 text-[var(--muted-foreground)]">
                    @if (entityType() === 'classes') {
                      Section {{ item.sectionName || '—' }}
                      @if (item.teacher?.name) {
                        · {{ item.teacher.name }}
                      }
                    } @else if (entityType() === 'students') {
                      {{ item.email || '—' }}
                      @if (item.classRoom?.className) {
                        · {{ item.classRoom.className }} ({{ item.classRoom.sectionName }})
                      }
                    } @else {
                      {{ item.email || '—' }} · {{ item.subject || '—' }}
                    }
                  </td>
                  <td class="px-4 py-3 text-right space-x-1">
                    @if (entityType() !== 'classes') {
                      <button
                        type="button"
                        (click)="openEditModal(item)"
                        class="p-1.5 rounded-md text-[var(--muted-foreground)] hover:text-blue-600 hover:bg-blue-500/10 cursor-pointer"
                        title="Edit Email"
                      >
                        <lucide-icon [img]="PencilIcon" class="w-4 h-4"></lucide-icon>
                      </button>
                    }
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

      <!-- Create / Edit Modal -->
      @if (modalOpen()) {
        <div class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 backdrop-blur-xs p-4">
          <div class="w-full max-w-md rounded-xl border border-[var(--border)] bg-[var(--card)] p-6 shadow-xl space-y-4">
            <div class="flex items-center justify-between">
              <h2 class="text-lg font-semibold">
                {{ editingId() ? 'Edit ' + singularLabel() : 'Add ' + singularLabel() }}
              </h2>
              <button type="button" (click)="modalOpen.set(false)" class="text-[var(--muted-foreground)] hover:text-[var(--foreground)]">
                <lucide-icon [img]="XIcon" class="w-4 h-4"></lucide-icon>
              </button>
            </div>

            <form (ngSubmit)="submitForm()" class="space-y-4">
              @if (!editingId()) {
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
              }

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
                <div class="space-y-1.5">
                  <label class="text-sm font-medium">Assign Teacher (optional)</label>
                  <select
                    [(ngModel)]="selectedTeacherId"
                    name="selectedTeacherId"
                    class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm"
                  >
                    <option value="">None</option>
                    @for (t of teachers(); track t.id) {
                      <option [value]="t.id">{{ t.name }} ({{ t.subject }})</option>
                    }
                  </select>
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

              @if (!editingId() && entityType() === 'students') {
                <div class="space-y-1.5">
                  <label class="text-sm font-medium">Class</label>
                  <select
                    [(ngModel)]="selectedClassId"
                    name="selectedClassId"
                    required
                    class="w-full h-10 px-3 rounded-lg border border-[var(--border)] bg-[var(--card)] text-sm"
                  >
                    <option value="">Select a class</option>
                    @for (c of classes(); track c.id) {
                      <option [value]="c.id">{{ c.className }} ({{ c.sectionName }})</option>
                    }
                  </select>
                </div>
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

              @if (!editingId() && entityType() === 'teachers') {
                <div class="grid grid-cols-3 gap-3">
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
                  <div class="space-y-1.5">
                    <label class="text-sm font-medium">Exp (yrs)</label>
                    <input
                      type="number"
                      [(ngModel)]="newExperience"
                      name="newExperience"
                      min="0"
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
                  class="px-4 py-2 rounded-lg border border-[var(--border)] text-sm font-medium cursor-pointer"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  class="px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium cursor-pointer"
                >
                  {{ editingId() ? 'Update' : 'Save' }}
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
  readonly PencilIcon = Pencil;
  readonly SearchIcon = Search;
  readonly Trash2Icon = Trash2;
  readonly XIcon = X;

  readonly entityType = signal<EntityType>('students');
  readonly items = signal<any[]>([]);
  readonly classes = signal<any[]>([]);
  readonly teachers = signal<any[]>([]);
  readonly search = signal('');
  readonly modalOpen = signal(false);
  readonly editingId = signal<number | string | null>(null);

  newName = '';
  newSection = 'A';
  newEmail = '';
  newPassword = '';
  newPhone = '';
  newSubject = '';
  newExperience = 1;
  selectedClassId = '';
  selectedTeacherId = '';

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
      this.api.getClasses().subscribe({ next: (d) => this.classes.set(d || []), error: () => {} });
      this.api.getTeachers().subscribe({ next: (d) => this.teachers.set(d || []), error: () => {} });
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

  openCreateModal(): void {
    this.editingId.set(null);
    this.newName = '';
    this.newSection = 'A';
    this.newEmail = '';
    this.newPassword = '';
    this.newPhone = '';
    this.newSubject = '';
    this.newExperience = 1;
    this.selectedClassId = this.classes()[0]?.id ? String(this.classes()[0].id) : '';
    this.selectedTeacherId = '';
    this.modalOpen.set(true);
  }

  openEditModal(item: any): void {
    this.editingId.set(item.id);
    this.newEmail = item.email || '';
    this.modalOpen.set(true);
  }

  submitForm(): void {
    const id = this.editingId();
    const type = this.entityType();

    if (id !== null) {
      const obs$ =
        type === 'teachers'
          ? this.api.updateTeacher(id, { email: this.newEmail })
          : this.api.updateStudent(id, { email: this.newEmail });

      obs$.subscribe({
        next: () => {
          this.toast.success(`${this.singularLabel()} updated`);
          this.modalOpen.set(false);
          this.loadItems();
        },
        error: (err) => this.toast.error('Update failed', err?.error?.message || 'Check input'),
      });
      return;
    }

    const obs$ =
      type === 'classes'
        ? this.api.createClass({
            className: this.newName,
            sectionName: this.newSection,
            teacherId: this.selectedTeacherId ? Number(this.selectedTeacherId) : null,
          })
        : type === 'teachers'
          ? this.api.createTeacher({
              name: this.newName,
              email: this.newEmail,
              phone: this.newPhone,
              subject: this.newSubject,
              experience: Number(this.newExperience) || 0,
            })
          : this.api.createStudent({
              name: this.newName,
              email: this.newEmail,
              password: this.newPassword,
              classRoomId: Number(this.selectedClassId),
            });

    obs$.subscribe({
      next: () => {
        this.toast.success(`${this.singularLabel()} created`);
        this.modalOpen.set(false);
        this.loadItems();
      },
      error: (err) => this.toast.error('Create failed', err?.error?.message || 'Check all required fields'),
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
      error: (err) => this.toast.error('Delete failed', err?.error?.message || 'Cannot delete record'),
    });
  }
}
