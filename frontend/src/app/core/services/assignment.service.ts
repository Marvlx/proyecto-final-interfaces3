import { Injectable } from '@angular/core';
import { API_URL } from '../config/api.config';
import { Assignment, AssignmentPayload } from '../models/academic.model';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class AssignmentService extends CrudService<Assignment, AssignmentPayload> {
  protected readonly endpoint = `${API_URL}/asignaciones`;
  readonly assignments = this.entities;

  protected entityId(assignment: Assignment): number {
    return assignment.id_asignacion;
  }
}
