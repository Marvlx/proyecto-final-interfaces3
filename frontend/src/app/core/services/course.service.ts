import { Injectable } from '@angular/core';
import { API_URL } from '../config/api.config';
import { Course, CoursePayload } from '../models/course.model';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class CourseService extends CrudService<Course, CoursePayload> {
  protected readonly endpoint = `${API_URL}/cursos`;
  readonly courses = this.entities;

  protected entityId(course: Course): number {
    return course.id_curso;
  }
}
