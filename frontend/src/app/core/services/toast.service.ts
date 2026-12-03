import { Injectable, signal } from '@angular/core';

export type ToastVariant = 'default' | 'success' | 'error' | 'warning';

export interface ToastItem {
  id: number;
  title: string;
  description?: string;
  variant: ToastVariant;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private counter = 0;
  readonly toasts = signal<ToastItem[]>([]);

  show(title: string, description?: string, variant: ToastVariant = 'default'): void {
    const id = ++this.counter;
    this.toasts.update((list) => [...list, { id, title, description, variant }]);
    setTimeout(() => this.dismiss(id), 4000);
  }

  success(title: string, description?: string): void {
    this.show(title, description, 'success');
  }

  error(title: string, description?: string): void {
    this.show(title, description, 'error');
  }

  dismiss(id: number): void {
    this.toasts.update((list) => list.filter((t) => t.id !== id));
  }
}
