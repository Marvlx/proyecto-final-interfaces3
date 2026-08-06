import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { UserPayload } from '../../core/models/user.model';
import { UserService } from '../../core/services/user.service';
import { UniqueUserValidator } from '../../core/validators/unique-user.validator';
import { IconComponent } from '../../shared/components/icon.component';
import { AutofocusDirective } from '../../shared/directives/autofocus.directive';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, IconComponent, AutofocusDirective],
  templateUrl: './user-form.component.html',
})
export class UserFormComponent implements OnInit {
  readonly editing = signal(false);
  readonly loadingRecord = signal(false);
  readonly saving = signal(false);
  readonly showPassword = signal(false);
  readonly error = signal('');
  readonly form;
  private userId: number | null = null;
  private originalDni: string | null = null;
  private originalEmail: string | null = null;

  constructor(
    fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private userService: UserService,
  ) {
    this.form = fb.nonNullable.group({
      nombre: ['', [Validators.required, Validators.maxLength(100)]],
      apellido: ['', [Validators.required, Validators.maxLength(100)]],
      dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      rol: ['ADMIN', Validators.required],
      estado: [true],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(64)]],
      especialidad: [''],
      grado_academico: [''],
      telefono: [''],
      dni_apoderado: [''],
      fecha_nacimiento: [''],
    });
    this.form.controls.dni.addAsyncValidators(
      UniqueUserValidator.dniExists(this.userService, () => this.originalDni),
    );
    this.form.controls.email.addAsyncValidators(
      UniqueUserValidator.emailExists(this.userService, () => this.originalEmail),
    );
    this.configureProfileValidators('ADMIN');
    this.form.controls.rol.valueChanges.subscribe((role) => this.configureProfileValidators(role));
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) return;
    this.userId = id;
    this.editing.set(true);
    this.form.controls.password.removeValidators(Validators.required);
    this.form.controls.password.updateValueAndValidity();
    this.loadingRecord.set(true);
    this.userService
      .getById(id)
      .pipe(finalize(() => this.loadingRecord.set(false)))
      .subscribe({
        next: (user) => {
          this.originalDni = user.dni;
          this.originalEmail = user.email;
          this.form.patchValue({
            nombre: user.nombre,
            apellido: user.apellido,
            dni: user.dni,
            email: user.email,
            rol: user.rol.toUpperCase(),
            estado: user.estado,
            password: '',
            especialidad: user.especialidad || '',
            grado_academico: user.grado_academico || '',
            telefono: user.telefono || '',
            dni_apoderado: user.dni_apoderado || '',
            fecha_nacimiento: user.fecha_nacimiento || '',
          });
        },
        error: () => this.router.navigate(['/usuarios']),
      });
  }

  invalid(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.touched && control.invalid;
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Completa los campos obligatorios.');
      return;
    }
    const value = this.form.getRawValue();
    const payload: UserPayload = {
      dni: value.dni.trim(),
      nombre: value.nombre.trim(),
      apellido: value.apellido.trim(),
      email: value.email.trim(),
      password: value.password || undefined,
      rol: value.rol as UserPayload['rol'],
      estado: value.estado,
      especialidad: value.especialidad.trim() || undefined,
      grado_academico: value.grado_academico.trim() || undefined,
      telefono: value.telefono.trim() || undefined,
      dni_apoderado: value.dni_apoderado.trim() || undefined,
      fecha_nacimiento: value.fecha_nacimiento || undefined,
    };
    this.saving.set(true);
    this.error.set('');
    const request = this.userId
      ? this.userService.update(this.userId, payload)
      : this.userService.create(payload);
    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => this.router.navigate(['/usuarios']),
      error: (response: HttpErrorResponse) =>
        this.error.set(response.error?.message || 'No se pudo guardar el usuario.'),
    });
  }

  private configureProfileValidators(role: string): void {
    const teacherFields = [this.form.controls.especialidad, this.form.controls.grado_academico];
    const studentFields = [this.form.controls.dni_apoderado, this.form.controls.fecha_nacimiento];
    [...teacherFields, ...studentFields, this.form.controls.telefono].forEach((control) =>
      control.clearValidators(),
    );
    if (role === 'PROFESOR')
      [...teacherFields, this.form.controls.telefono].forEach((control) =>
        control.addValidators(Validators.required),
      );
    if (role === 'ESTUDIANTE')
      [...studentFields, this.form.controls.telefono].forEach((control) =>
        control.addValidators(Validators.required),
      );
    this.form.controls.dni_apoderado.addValidators(Validators.pattern(/^$|^\d{8}$/));
    [...teacherFields, ...studentFields, this.form.controls.telefono].forEach((control) =>
      control.updateValueAndValidity({ emitEvent: false }),
    );
  }
}
