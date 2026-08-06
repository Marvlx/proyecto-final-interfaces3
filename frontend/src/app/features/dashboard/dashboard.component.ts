import { Component, OnInit, computed, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { AssignmentService } from '../../core/services/assignment.service';
import { AuthService } from '../../core/services/auth.service';
import { CourseService } from '../../core/services/course.service';
import { EnrollmentService } from '../../core/services/enrollment.service';
import { GradeService } from '../../core/services/grade.service';
import { SectionService } from '../../core/services/section.service';
import { UserService } from '../../core/services/user.service';
import { IconComponent } from '../../shared/components/icon.component';
import { calculateWeightedAverage } from '../../shared/utils/grade.util';

@Component({
  standalone: true,
  imports: [RouterLink, IconComponent],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent implements OnInit {
  readonly error = signal('');
  readonly firstName = computed(() => this.auth.session()?.name.split(' ')[0] ?? '');
  readonly activeSections = computed(
    () => this.sections.sections().filter((item) => item.estado).length,
  );
  readonly average = computed(() => {
    const value = calculateWeightedAverage(this.grades.grades());
    return value === null ? '—' : value.toFixed(1);
  });

  constructor(
    public users: UserService,
    public courses: CourseService,
    public sections: SectionService,
    public enrollments: EnrollmentService,
    public grades: GradeService,
    public assignments: AssignmentService,
    public auth: AuthService,
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.error.set('');
    forkJoin({
      users: this.auth.hasRole(['admin']) ? this.users.getAll() : of([]),
      courses: this.courses.getAll(),
      sections: this.sections.getAll(),
      grades: this.grades.getAll(),
      enrollments: this.auth.hasRole(['profesor']) ? of([]) : this.enrollments.getAll(),
      assignments: this.auth.hasRole(['profesor']) ? this.assignments.getAll() : of([]),
    }).subscribe({
      error: () => this.error.set('No fue posible cargar el resumen. Inténtalo nuevamente.'),
    });
  }

  welcomeMessage(): string {
    return this.auth.hasRole(['admin'])
      ? 'Este es el resumen general del Colegio Génesis.'
      : this.auth.hasRole(['profesor'])
        ? 'Revisa tus cursos asignados y el avance de calificaciones.'
        : 'Consulta tu matrícula, cursos y resultados académicos.';
  }
  academicAction(): string {
    return this.auth.hasRole(['admin'])
      ? 'gestión académica'
      : this.auth.hasRole(['profesor'])
        ? 'mi aula'
        : 'mi progreso';
  }
  fourthMetric(): string | number {
    return this.auth.hasRole(['profesor'])
      ? this.grades.grades().length
      : this.auth.hasRole(['estudiante'])
        ? this.average()
        : this.enrollments.enrollments().length;
  }

  profileSummary(): string {
    return this.auth.hasRole(['admin']) ? 'Comunidad educativa' : 'Información vigente';
  }

  guidanceMessage(): string {
    return this.auth.hasRole(['admin'])
      ? 'Supervisa la actividad académica del colegio durante el periodo'
      : this.auth.hasRole(['profesor'])
        ? 'Mantén al día el progreso de tus estudiantes'
        : 'Revisa tu avance y tus resultados durante el periodo';
  }
}
