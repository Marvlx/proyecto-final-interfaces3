import { Injectable } from '@angular/core';
import { API_URL } from '../config/api.config';
import { Enrollment, EnrollmentPayload } from '../models/academic.model';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class EnrollmentService extends CrudService<Enrollment, EnrollmentPayload> {
  protected readonly endpoint = `${API_URL}/matriculas`;
  readonly enrollments = this.entities;

  protected entityId(enrollment: Enrollment): number {
    return enrollment.id_matricula;
  }
}
