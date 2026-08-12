import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable, finalize, forkJoin, of } from 'rxjs';
import { Assignment, Enrollment, Grade, Section } from '../../core/models/academic.model';
import { AssignmentService } from '../../core/services/assignment.service';
import { AuthService } from '../../core/services/auth.service';
import { CourseService } from '../../core/services/course.service';
import { EnrollmentService } from '../../core/services/enrollment.service';
import { GradeService } from '../../core/services/grade.service';
import { PeopleService } from '../../core/services/people.service';
import { SectionService } from '../../core/services/section.service';
import { IconComponent } from '../../shared/components/icon.component';
import { calculateWeightedAverage } from '../../shared/utils/grade.util';

@Component({
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule, IconComponent],
  templateUrl: './academic.component.html',
})
export class AcademicComponent implements OnInit {
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly editingSectionId = signal<number | null>(null);
  readonly editingAssignmentId = signal<number | null>(null);
  readonly editingEnrollmentId = signal<number | null>(null);
  readonly editingGradeId = signal<number | null>(null);
  readonly teacherSearch = signal('');
  readonly studentSearch = signal('');
  readonly enrollmentDate = signal(this.localDate());
  readonly selectedGradeCourseId = signal(0);
  readonly selectedGradeStudentId = signal(0);
  readonly isAdmin = computed(() => this.auth.hasRole(['admin']));
  readonly isProfessor = computed(() => this.auth.hasRole(['profesor']));
  readonly isStudent = computed(() => this.auth.hasRole(['estudiante']));
  readonly pageTitle = computed(() =>
    this.isAdmin()
      ? 'Gestión académica'
      : this.isProfessor()
        ? 'Aula del profesor'
        : 'Mi progreso académico',
  );
  readonly pageDescription = computed(() =>
    this.isAdmin()
      ? 'Coordina secciones, asignaciones, matrículas y notas.'
      : this.isProfessor()
        ? 'Consulta tus cursos y registra calificaciones.'
        : 'Consulta tu matrícula y tus resultados por curso.',
  );
  readonly averageGrade = computed(() => {
    const value = calculateWeightedAverage(this.grades.grades());
    return value === null ? '—' : value.toFixed(1);
  });
  readonly availableGradeCourses = computed(() => {
    if (this.isAdmin()) return this.courses.courses();
    const ids = new Set(
      this.assignments
        .assignments()
        .filter((item) => item.estado)
        .map((item) => item.id_curso),
    );
    return this.courses.courses().filter((item) => ids.has(item.id_curso));
  });
  readonly filteredTeachers = computed(() => {
    const query = this.teacherSearch().trim().toLocaleLowerCase('es');
    if (!query) return this.people.teachers();
    return this.people
      .teachers()
      .filter((teacher) =>
        `${teacher.nombre} ${teacher.dni} ${teacher.especialidad}`
          .toLocaleLowerCase('es')
          .includes(query),
      );
  });
  readonly filteredStudents = computed(() => {
    const query = this.studentSearch().trim().toLocaleLowerCase('es');
    if (!query) return this.people.students();
    return this.people
      .students()
      .filter((student) =>
        `${student.nombre} ${student.dni}`.toLocaleLowerCase('es').includes(query),
      );
  });
  readonly gradeStudents = computed(() => {
    const course = this.courses
      .courses()
      .find((item) => item.id_curso === this.selectedGradeCourseId());
    if (!course) return [];
    const enrolledStudentIds = new Set(
      this.enrollments
        .enrollments()
        .filter((item) => item.estado && item.id_seccion === course.id_seccion)
        .map((item) => item.id_alumno),
    );
    return this.people.students().filter((student) => enrolledStudentIds.has(student.id_alumno));
  });
  readonly selectedStudentGradeCount = computed(() =>
    this.gradeCountFor(this.selectedGradeCourseId(), this.selectedGradeStudentId()),
  );
  readonly sectionForm;
  readonly assignmentForm;
  readonly enrollmentForm;
  readonly gradeForm;

  constructor(
    fb: FormBuilder,
    public auth: AuthService,
    public sections: SectionService,
    public courses: CourseService,
    public people: PeopleService,
    public assignments: AssignmentService,
    public enrollments: EnrollmentService,
    public grades: GradeService,
  ) {
    this.sectionForm = fb.nonNullable.group({
      nombre_seccion: ['', Validators.required],
      periodo_academico: ['2026-II', Validators.required],
      capacidad_maxima: [30, [Validators.required, Validators.min(1), Validators.max(80)]],
      estado: [true],
    });
    this.assignmentForm = fb.nonNullable.group({
      id_docente: [0, Validators.min(1)],
      id_curso: [0, Validators.min(1)],
      estado: [true],
    });
    this.enrollmentForm = fb.nonNullable.group({
      id_alumno: [0, Validators.min(1)],
      id_seccion: [0, Validators.min(1)],
      estado: [true],
    });
    this.gradeForm = fb.nonNullable.group({
      id_curso: [0, Validators.min(1)],
      id_alumno: [0, Validators.min(1)],
      nombre_evaluacion: ['', Validators.required],
      calificacion: [0, [Validators.required, Validators.min(0), Validators.max(20)]],
      ponderacion: [33, [Validators.required, Validators.min(1), Validators.max(100)]],
    });
    this.gradeForm.controls.id_curso.valueChanges.subscribe((courseId) => {
      this.selectedGradeCourseId.set(courseId);
      const selectedStudentId = this.gradeForm.controls.id_alumno.value;
      if (
        selectedStudentId &&
        !this.gradeStudents().some((student) => student.id_alumno === selectedStudentId)
      ) {
        this.gradeForm.controls.id_alumno.setValue(0);
      }
    });
    this.gradeForm.controls.id_alumno.valueChanges.subscribe((studentId) =>
      this.selectedGradeStudentId.set(studentId),
    );
  }

  ngOnInit(): void {
    this.loadData();
  }
  loadData(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      sections: this.sections.getAll(),
      courses: this.courses.getAll(),
      grades: this.grades.getAll(),
      teachers: this.isAdmin() ? this.people.getTeachers() : of([]),
      students: !this.isStudent() ? this.people.getStudents() : of([]),
      assignments: !this.isStudent() ? this.assignments.getAll() : of([]),
      enrollments: this.enrollments.getAll(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        error: () => this.error.set('No fue posible cargar toda la información académica.'),
      });
  }
  saveSection(): void {
    if (this.sectionForm.invalid) return this.touch(this.sectionForm);
    const value = this.sectionForm.getRawValue();
    const id = this.editingSectionId();
    this.run(id ? this.sections.update(id, value) : this.sections.create(value), () =>
      this.cancelSectionEdit(),
    );
  }
  editSection(item: Section): void {
    this.editingSectionId.set(item.id_seccion);
    this.sectionForm.setValue({
      nombre_seccion: item.nombre_seccion,
      periodo_academico: item.periodo_academico,
      capacidad_maxima: item.capacidad_maxima,
      estado: item.estado,
    });
  }
  cancelSectionEdit(): void {
    this.editingSectionId.set(null);
    this.sectionForm.reset({
      nombre_seccion: '',
      periodo_academico: '2026-II',
      capacidad_maxima: 30,
      estado: true,
    });
  }
  saveAssignment(): void {
    if (this.assignmentForm.invalid) return this.touch(this.assignmentForm);
    const id = this.editingAssignmentId();
    const value = this.assignmentForm.getRawValue();
    this.run(id ? this.assignments.update(id, value) : this.assignments.create(value), () =>
      this.cancelAssignmentEdit(),
    );
  }
  editAssignment(item: Assignment): void {
    this.teacherSearch.set('');
    this.editingAssignmentId.set(item.id_asignacion);
    this.assignmentForm.setValue({
      id_docente: item.id_docente,
      id_curso: item.id_curso,
      estado: item.estado,
    });
  }
  cancelAssignmentEdit(): void {
    this.editingAssignmentId.set(null);
    this.teacherSearch.set('');
    this.assignmentForm.reset({ id_docente: 0, id_curso: 0, estado: true });
  }
  saveEnrollment(): void {
    if (this.enrollmentForm.invalid) return this.touch(this.enrollmentForm);
    const id = this.editingEnrollmentId();
    const value = this.enrollmentForm.getRawValue();
    this.run(id ? this.enrollments.update(id, value) : this.enrollments.create(value), () => {
      this.cancelEnrollmentEdit();
      this.sections.getAll().subscribe();
    });
  }
  editEnrollment(item: Enrollment): void {
    this.studentSearch.set('');
    this.editingEnrollmentId.set(item.id_matricula);
    this.enrollmentDate.set(item.fecha_matricula);
    this.enrollmentForm.setValue({
      id_alumno: item.id_alumno,
      id_seccion: item.id_seccion,
      estado: item.estado,
    });
  }
  cancelEnrollmentEdit(): void {
    this.editingEnrollmentId.set(null);
    this.studentSearch.set('');
    this.enrollmentDate.set(this.localDate());
    this.enrollmentForm.reset({
      id_alumno: 0,
      id_seccion: 0,
      estado: true,
    });
  }
  saveGrade(): void {
    if (this.gradeForm.invalid) return this.touch(this.gradeForm);
    const id = this.editingGradeId();
    if (!id && this.selectedStudentGradeCount() >= 3) {
      this.error.set('Solo se permiten 3 notas por alumno y curso.');
      return;
    }
    const value = this.gradeForm.getRawValue();
    this.run(id ? this.grades.update(id, value) : this.grades.create(value), () =>
      this.cancelGradeEdit(),
    );
  }
  editGrade(item: Grade): void {
    this.editingGradeId.set(item.id_nota);
    this.gradeForm.setValue({
      id_curso: item.id_curso,
      id_alumno: item.id_alumno,
      nombre_evaluacion: item.nombre_evaluacion,
      calificacion: item.calificacion,
      ponderacion: item.ponderacion,
    });
  }
  cancelGradeEdit(): void {
    this.editingGradeId.set(null);
    this.gradeForm.reset({
      id_curso: 0,
      id_alumno: 0,
      nombre_evaluacion: '',
      calificacion: 0,
      ponderacion: 33,
    });
  }
  gradeCountFor(courseId: number, studentId: number): number {
    if (!courseId || !studentId) return 0;
    return this.grades
      .grades()
      .filter((grade) => grade.id_curso === courseId && grade.id_alumno === studentId).length;
  }
  averageFor(item: Grade): string {
    const related = this.grades
      .grades()
      .filter((grade) => grade.id_curso === item.id_curso && grade.id_alumno === item.id_alumno);
    const value = calculateWeightedAverage(related);
    return value === null ? '—' : value.toFixed(1);
  }
  deleteSection(item: Section): void {
    if (confirm(`¿Eliminar la sección ${item.nombre_seccion}?`))
      this.run(this.sections.delete(item.id_seccion));
  }
  deleteAssignment(item: Assignment): void {
    if (confirm(`¿Retirar la asignación de ${item.docente}?`))
      this.run(this.assignments.delete(item.id_asignacion));
  }
  deleteEnrollment(item: Enrollment): void {
    if (confirm(`¿Eliminar la matrícula de ${item.alumno}?`))
      this.run(this.enrollments.delete(item.id_matricula), () =>
        this.sections.getAll().subscribe(),
      );
  }
  deleteGrade(item: Grade): void {
    if (confirm(`¿Eliminar la nota de ${item.alumno}?`)) this.run(this.grades.delete(item.id_nota));
  }

  private touch(form: { markAllAsTouched(): void }): void {
    form.markAllAsTouched();
    this.error.set('Completa los campos obligatorios.');
  }
  private localDate(): string {
    const date = new Date();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
  }
  private run(request: Observable<unknown>, success?: () => void): void {
    this.saving.set(true);
    this.error.set('');
    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => success?.(),
      error: (response: HttpErrorResponse) =>
        this.error.set(response.error?.message || 'No se pudo completar la operación.'),
    });
  }
}
