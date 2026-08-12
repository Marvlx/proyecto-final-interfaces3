import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AppRole, User } from '../../core/models/user.model';
import { UserService } from '../../core/services/user.service';
import { IconComponent } from '../../shared/components/icon.component';
import { InitialsPipe } from '../../shared/pipes/initials.pipe';

@Component({
  standalone: true,
  imports: [DatePipe, FormsModule, RouterLink, IconComponent, InitialsPipe],
  templateUrl: './user-list.component.html',
})
export class UserListComponent implements OnInit {
  readonly search = signal('');
  readonly roleFilter = signal<AppRole | 'all'>('all');
  readonly loading = signal(true);
  readonly deleting = signal(false);
  readonly error = signal('');
  readonly deleteCandidate = signal<User | null>(null);

  readonly filteredUsers = computed(() => {
    const query = this.search().trim().toLocaleLowerCase('es');
    return this.userService.users().filter((user) => {
      const text = `${user.nombre} ${user.apellido} ${user.dni} ${user.email}`.toLocaleLowerCase(
        'es',
      );
      return (
        (!query || text.includes(query)) &&
        (this.roleFilter() === 'all' || user.rol === this.roleFilter())
      );
    });
  });

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading.set(true);
    this.error.set('');
    this.userService
      .getAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        error: () => this.error.set('No pudimos cargar los usuarios.'),
      });
  }

  fullName(user: User): string {
    return `${user.nombre} ${user.apellido}`;
  }

  roleLabel(role: AppRole): string {
    return role === 'admin' ? 'Administrador' : role === 'profesor' ? 'Profesor' : 'Estudiante';
  }

  clearFilters(): void {
    this.search.set('');
    this.roleFilter.set('all');
  }

  confirmDelete(user: User): void {
    this.deleting.set(true);
    this.userService
      .delete(user.id_usuario)
      .pipe(finalize(() => this.deleting.set(false)))
      .subscribe({
        next: () => this.deleteCandidate.set(null),
        error: (response: HttpErrorResponse) => {
          this.deleteCandidate.set(null);
          this.error.set(response.error?.message || 'No se pudo eliminar el usuario.');
        },
      });
  }
}
