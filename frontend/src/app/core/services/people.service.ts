import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../config/api.config';
import { Student, Teacher } from '../models/academic.model';

@Injectable({ providedIn: 'root' })
export class PeopleService {
  private readonly teachersState = signal<Teacher[]>([]);
  private readonly studentsState = signal<Student[]>([]);

  readonly teachers = this.teachersState.asReadonly();
  readonly students = this.studentsState.asReadonly();

  constructor(private http: HttpClient) {}

  getTeachers(): Observable<Teacher[]> {
    return this.http
      .get<Teacher[]>(`${API_URL}/docentes`)
      .pipe(tap((items) => this.teachersState.set(items)));
  }

  getStudents(): Observable<Student[]> {
    return this.http
      .get<Student[]>(`${API_URL}/alumnos`)
      .pipe(tap((items) => this.studentsState.set(items)));
  }
}
