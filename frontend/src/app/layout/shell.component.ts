import { Component, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { IconComponent } from '../shared/components/icon.component';
import { InitialsPipe } from '../shared/pipes/initials.pipe';

@Component({
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, InitialsPipe, IconComponent],
  templateUrl: './shell.component.html',
})
export class ShellComponent {
  readonly menuOpen = signal(false);

  constructor(public auth: AuthService) {}

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  academicLabel(): string {
    return this.auth.hasRole(['admin'])
      ? 'Gestión académica'
      : this.auth.hasRole(['profesor'])
        ? 'Aula del profesor'
        : 'Mi progreso';
  }
}
