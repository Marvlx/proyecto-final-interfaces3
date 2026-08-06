import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { IconComponent } from '../../shared/components/icon.component';

@Component({
  standalone: true,
  imports: [RouterLink, IconComponent],
  templateUrl: './access-denied.component.html',
})
export class AccessDeniedComponent {}
