import { Injectable } from '@angular/core';
import { API_URL } from '../config/api.config';
import { Section, SectionPayload } from '../models/academic.model';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class SectionService extends CrudService<Section, SectionPayload> {
  protected readonly endpoint = `${API_URL}/secciones`;
  readonly sections = this.entities;

  protected entityId(section: Section): number {
    return section.id_seccion;
  }
}
