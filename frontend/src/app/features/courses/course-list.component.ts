import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { Course } from '../../core/models/course.model';
import { AuthService } from '../../core/services/auth.service';
import { CourseService } from '../../core/services/course.service';
import { SectionService } from '../../core/services/section.service';
import { IconComponent } from '../../shared/components/icon.component';

@Component({
  standalone: true,
  imports: [DatePipe, FormsModule, RouterLink, IconComponent],
  templateUrl: './course-list.component.html',
})
export class CourseListComponent implements OnInit {
  readonly search = signal('');
  readonly sectionFilter = signal(0);
  readonly loading = signal(true);
  readonly deleting = signal(false);
  readonly error = signal('');
  readonly deleteCandidate = signal<Course | null>(null);
  readonly activeSections = computed(
    () => this.sections.sections().filter((item) => item.estado).length,
  );
  readonly filteredCourses = computed(() => {
    const query = this.search().trim().toLocaleLowerCase('es');
    return this.courseService
      .courses()
      .filter(
        (course) =>
          (!query ||
            `${course.nombre} ${course.descripcion} ${course.nombre_seccion}`
              .toLocaleLowerCase('es')
              .includes(query)) &&
          (!this.sectionFilter() || course.id_seccion === this.sectionFilter()),
      );
  });

  constructor(
    public courseService: CourseService,
    public sections: SectionService,
    public auth: AuthService,
  ) {}
  ngOnInit(): void {
    this.loadCourses();
  }
  loadCourses(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin([this.courseService.getAll(), this.sections.getAll()])
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({ error: () => this.error.set('No pudimos cargar los cursos.') });
  }
  periodFor(id: number): string {
    return this.sections.sections().find((item) => item.id_seccion === id)?.periodo_academico || '';
  }
  clearFilters(): void {
    this.search.set('');
    this.sectionFilter.set(0);
  }
  confirmDelete(course: Course): void {
    this.deleting.set(true);
    this.courseService
      .delete(course.id_curso)
      .pipe(finalize(() => this.deleting.set(false)))
      .subscribe({
        next: () => this.deleteCandidate.set(null),
        error: (response: HttpErrorResponse) => {
          this.deleteCandidate.set(null);
          this.error.set(response.error?.message || 'No se pudo eliminar el curso.');
        },
      });
  }
}
