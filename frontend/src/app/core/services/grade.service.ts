import { Injectable } from '@angular/core';
import { API_URL } from '../config/api.config';
import { Grade, GradePayload } from '../models/academic.model';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class GradeService extends CrudService<Grade, GradePayload> {
  protected readonly endpoint = `${API_URL}/notas`;
  readonly grades = this.entities;

  protected entityId(grade: Grade): number {
    return grade.id_nota;
  }
}
