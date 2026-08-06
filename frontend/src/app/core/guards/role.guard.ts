import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AppRole } from '../models/user.model';
import { AuthService } from '../services/auth.service';

export const roleGuard: CanActivateFn = (route) => {
  const roles = route.data['roles'] as AppRole[];
  return inject(AuthService).hasRole(roles) || inject(Router).createUrlTree(['/acceso-denegado']);
};
