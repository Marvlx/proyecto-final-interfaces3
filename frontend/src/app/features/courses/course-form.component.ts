import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize, forkJoin, of } from 'rxjs';
import { CoursePayload } from '../../core/models/course.model';
import { CourseService } from '../../core/services/course.service';
import { SectionService } from '../../core/services/section.service';
import { IconComponent } from '../../shared/components/icon.component';
import { AutofocusDirective } from '../../shared/directives/autofocus.directive';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, IconComponent, AutofocusDirective],
  templateUrl: './course-form.component.html',
})
export class CourseFormComponent implements OnInit {
  readonly editing = signal(false);
  readonly loadingRecord = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly form;
  private courseId: number | null = null;
  constructor(
    fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private courseService: CourseService,
    public sections: SectionService,
  ) {
    this.form = fb.nonNullable.group({
      id_seccion: [0, [Validators.required, Validators.min(1)]],
      nombre: ['', [Validators.required, Validators.maxLength(150)]],
      descripcion: ['', Validators.maxLength(2000)],
      estado: [true],
    });
  }
  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (Number.isInteger(id) && id > 0) {
      this.courseId = id;
      this.editing.set(true);
    }
    forkJoin({
      sections: this.sections.getAll(),
      course: this.courseId ? this.courseService.getById(this.courseId) : of(null),
    })
      .pipe(finalize(() => this.loadingRecord.set(false)))
      .subscribe({
        next: ({ course }) => {
          if (course) this.form.patchValue(course);
        },
        error: () => this.router.navigate(['/cursos']),
      });
  }
  invalid(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.touched && control.invalid;
  }
  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const payload: CoursePayload = {
      id_seccion: Number(value.id_seccion),
      nombre: value.nombre.trim(),
      descripcion: value.descripcion.trim(),
      estado: value.estado,
    };
    this.saving.set(true);
    this.error.set('');
    const request = this.courseId
      ? this.courseService.update(this.courseId, payload)
      : this.courseService.create(payload);
    request
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => this.router.navigate(['/cursos']),
        error: (response: HttpErrorResponse) =>
          this.error.set(response.error?.message || 'No se pudo guardar el curso.'),
      });
  }
}
