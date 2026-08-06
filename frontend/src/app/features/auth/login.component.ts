import { HttpErrorResponse } from '@angular/common/http';
import { Component, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { IconComponent } from '../../shared/components/icon.component';
import { AutofocusDirective } from '../../shared/directives/autofocus.directive';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, AutofocusDirective, IconComponent],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  readonly showPassword = signal(false);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly form;

  constructor(
    fb: FormBuilder,
    private auth: AuthService,
    private router: Router,
    private route: ActivatedRoute,
  ) {
    this.form = fb.nonNullable.group({
      dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(64)]],
    });
  }

  isInvalid(control: 'dni' | 'password'): boolean {
    const field = this.form.controls[control];
    return field.touched && field.invalid;
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.error.set('');
    const { dni, password } = this.form.getRawValue();

    this.auth
      .login(dni, password)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => {
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
          this.router.navigateByUrl(returnUrl || '/dashboard');
        },
        error: (response: HttpErrorResponse) => {
          this.error.set(
            response.error?.message || 'No fue posible iniciar sesión. Inténtalo nuevamente.',
          );
        },
      });
  }
}
