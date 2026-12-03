import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // Profile
  getProfile(): Observable<any> {
    return this.http.get(`${API_BASE_URL}/profile`);
  }

  // Classes
  getClasses(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/classes`);
  }
  createClass(data: any): Observable<any> {
    return this.http.post(`${API_BASE_URL}/classes`, data);
  }
  updateClass(id: number | string, data: any): Observable<any> {
    return this.http.put(`${API_BASE_URL}/classes/${id}`, data);
  }
  deleteClass(id: number | string): Observable<any> {
    return this.http.delete(`${API_BASE_URL}/classes/${id}`);
  }

  // Students
  getStudents(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/students`);
  }
  createStudent(data: any): Observable<any> {
    return this.http.post(`${API_BASE_URL}/students`, data);
  }
  updateStudent(id: number | string, data: any): Observable<any> {
    return this.http.put(`${API_BASE_URL}/students/${id}`, data);
  }
  deleteStudent(id: number | string): Observable<any> {
    return this.http.delete(`${API_BASE_URL}/students/${id}`);
  }

  // Teachers
  getTeachers(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/teachers`);
  }
  createTeacher(data: any): Observable<any> {
    return this.http.post(`${API_BASE_URL}/teachers`, data);
  }
  updateTeacher(id: number | string, data: any): Observable<any> {
    return this.http.put(`${API_BASE_URL}/teachers/${id}`, data);
  }
  deleteTeacher(id: number | string): Observable<any> {
    return this.http.delete(`${API_BASE_URL}/teachers/${id}`);
  }

  // Attendance
  getAttendance(params?: { classId?: string | number; date?: string }): Observable<any[]> {
    let httpParams = new HttpParams();
    if (params?.classId) httpParams = httpParams.set('classId', String(params.classId));
    if (params?.date) httpParams = httpParams.set('date', params.date);
    return this.http.get<any[]>(`${API_BASE_URL}/attendance`, { params: httpParams });
  }
  markAttendance(payload: any): Observable<any> {
    return this.http.post(`${API_BASE_URL}/attendance`, payload);
  }

  // Reports
  getReports(params?: { classId?: string | number; startDate?: string; endDate?: string }): Observable<any> {
    let httpParams = new HttpParams();
    if (params?.classId) httpParams = httpParams.set('classId', String(params.classId));
    if (params?.startDate) httpParams = httpParams.set('startDate', params.startDate);
    if (params?.endDate) httpParams = httpParams.set('endDate', params.endDate);
    return this.http.get(`${API_BASE_URL}/attendance/report`, { params: httpParams });
  }

  // Admin
  getAdminUsers(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/admin/users`);
  }
}
