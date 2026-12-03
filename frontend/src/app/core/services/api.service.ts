import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, forkJoin } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED';

export interface AttendanceMarkPayload {
  studentId: number;
  teacherId?: number | null;
  attendanceDate: string;
  status: AttendanceStatus;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // Profile
  getProfile(): Observable<any> {
    return this.http.get(`${API_BASE_URL}/profile/me`);
  }

  // Classes
  getClasses(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/getAllClassRoom`);
  }
  createClass(data: { className: string; sectionName?: string; teacherId?: number | null }): Observable<any> {
    return this.http.post(`${API_BASE_URL}/createClass`, data, { responseType: 'text' });
  }
  assignTeacherToClass(classId: number | string, teacherId: number | string): Observable<any> {
    return this.http.put(`${API_BASE_URL}/classId:/${classId}/teacherId:/${teacherId}`, {}, { responseType: 'text' });
  }
  deleteClass(id: number | string): Observable<any> {
    return this.http.delete(`${API_BASE_URL}/deleteClass/${id}`, { responseType: 'text' });
  }

  // Students
  getStudents(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/getAllStudent`);
  }
  createStudent(data: { name: string; email: string; password: string; classRoomId: number }): Observable<any> {
    return this.http.post(`${API_BASE_URL}/addStudent`, data);
  }
  updateStudent(id: number | string, data: { email: string }): Observable<any> {
    return this.http.put(`${API_BASE_URL}/updateStudent/${id}`, data);
  }
  deleteStudent(id: number | string): Observable<any> {
    return this.http.delete(`${API_BASE_URL}/deleteStudent/${id}`, { responseType: 'text' });
  }

  // Teachers
  getTeachers(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/getAllTeacher`);
  }
  createTeacher(data: { name: string; email: string; phone: string; subject: string; experience: number }): Observable<any> {
    return this.http.post(`${API_BASE_URL}/addTeacher`, data);
  }
  updateTeacher(id: number | string, data: { email: string }): Observable<any> {
    return this.http.put(`${API_BASE_URL}/updateTeacher/${id}`, data);
  }
  deleteTeacher(id: number | string): Observable<any> {
    return this.http.delete(`${API_BASE_URL}/deleteTeacher/${id}`, { responseType: 'text' });
  }

  // Attendance
  getAttendanceByDate(date: string): Observable<any[]> {
    const params = new HttpParams().set('date', date);
    return this.http.get<any[]>(`${API_BASE_URL}/attendance/date`, { params });
  }
  markAttendanceBatch(records: AttendanceMarkPayload[]): Observable<any[]> {
    return forkJoin(records.map((r) => this.http.post(`${API_BASE_URL}/attendance/mark`, r)));
  }

  // Reports
  getDailyReport(date: string): Observable<any> {
    const params = new HttpParams().set('date', date);
    return this.http.get(`${API_BASE_URL}/reports/attendance/daily`, { params });
  }
  getClassSummaryReport(classRoomId: string | number): Observable<any> {
    return this.http.get(`${API_BASE_URL}/reports/attendance/class/${classRoomId}/summary`);
  }

  // Admin
  getAdminUsers(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/admin/users`);
  }
  createInvitation(payload: { role: string; studentId?: number | null; teacherId?: number | null; expiresInHours?: number }): Observable<any> {
    return this.http.post(`${API_BASE_URL}/admin/invitations`, payload);
  }
}
