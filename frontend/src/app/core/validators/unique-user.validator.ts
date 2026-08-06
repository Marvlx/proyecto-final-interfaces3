import { AbstractControl, AsyncValidatorFn, ValidationErrors } from '@angular/forms';
import { Observable, catchError, map, of, switchMap, timer } from 'rxjs';
import { UserService } from '../services/user.service';

export class UniqueUserValidator {
  static dniExists(userService: UserService, currentValue: () => string | null): AsyncValidatorFn {
    return this.existsValidator(
      (value) => userService.checkDniExists(value),
      currentValue,
      'dniExists',
    );
  }

  static emailExists(userService: UserService, currentValue: () => string | null): AsyncValidatorFn {
    return this.existsValidator(
      (value) => userService.checkEmailExists(value),
      currentValue,
      'emailExists',
    );
  }

  private static existsValidator(
    request: (value: string) => Observable<boolean>,
    currentValue: () => string | null,
    errorKey: string,
  ): AsyncValidatorFn {
    return (control: AbstractControl): Observable<ValidationErrors | null> => {
      const value = String(control.value || '').trim();
      if (!value || value.toLocaleLowerCase('es') === currentValue()?.toLocaleLowerCase('es')) {
        return of(null);
      }
      return timer(350).pipe(
        switchMap(() => request(value)),
        map((exists) => (exists ? { [errorKey]: true } : null)),
        catchError(() => of(null)),
      );
    };
  }
}
