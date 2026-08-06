import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config/api.config';
import { User, UserPayload } from '../models/user.model';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class UserService extends CrudService<User, UserPayload> {
  protected readonly endpoint = `${API_URL}/usuarios`;
  readonly users = this.entities;

  protected entityId(user: User): number {
    return user.id_usuario;
  }

  checkDniExists(dni: string): Observable<boolean> {
    return this.http.get<boolean>(`${this.endpoint}/check-dni/${encodeURIComponent(dni)}`);
  }

  checkEmailExists(email: string): Observable<boolean> {
    return this.http.get<boolean>(`${this.endpoint}/check-email/${encodeURIComponent(email)}`);
  }
}
