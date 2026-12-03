import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards/auth.guard';
import { MainLayoutComponent } from './shared/layout/main-layout.component';
import { LoginComponent } from './features/auth/login.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { MarkAttendanceComponent } from './features/attendance/mark-attendance.component';
import { ReportsComponent } from './features/reports/reports.component';
import { DirectoryComponent } from './features/directory/directory.component';
import { ProfileComponent } from './features/profile/profile.component';
import { AdminComponent } from './features/admin/admin.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'attendance', component: MarkAttendanceComponent },
      { path: 'reports', component: ReportsComponent },
      { path: 'classes', component: DirectoryComponent, data: { entityType: 'classes' } },
      { path: 'students', component: DirectoryComponent, data: { entityType: 'students' } },
      { path: 'teachers', component: DirectoryComponent, data: { entityType: 'teachers' } },
      { path: 'profile', component: ProfileComponent },
      { path: 'admin', component: AdminComponent, canActivate: [roleGuard(['ADMIN'])] },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
