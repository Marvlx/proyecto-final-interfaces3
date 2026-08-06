import { HttpClient } from '@angular/common/http';
import { Signal, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

export abstract class CrudService<TEntity, TPayload> {
  protected readonly http = inject(HttpClient);
  protected abstract readonly endpoint: string;

  private readonly state = signal<TEntity[]>([]);
  protected readonly entities: Signal<TEntity[]> = this.state.asReadonly();

  protected abstract entityId(entity: TEntity): number;

  getAll(): Observable<TEntity[]> {
    return this.http
      .get<TEntity[]>(this.endpoint)
      .pipe(tap((entities) => this.state.set(entities)));
  }

  getById(id: number): Observable<TEntity> {
    return this.http.get<TEntity>(`${this.endpoint}/${id}`);
  }

  create(payload: TPayload): Observable<TEntity> {
    return this.http
      .post<TEntity>(this.endpoint, payload)
      .pipe(tap((created) => this.state.update((entities) => [...entities, created])));
  }

  update(id: number, payload: TPayload): Observable<TEntity> {
    return this.http.put<TEntity>(`${this.endpoint}/${id}`, payload).pipe(
      tap((updated) =>
        this.state.update((entities) =>
          entities.map((entity) => (this.entityId(entity) === id ? updated : entity)),
        ),
      ),
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.endpoint}/${id}`).pipe(
      tap(() =>
        this.state.update((entities) =>
          entities.filter((entity) => this.entityId(entity) !== id),
        ),
      ),
    );
  }
}
