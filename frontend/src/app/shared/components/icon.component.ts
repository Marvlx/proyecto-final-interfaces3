import { Component, input } from '@angular/core';

export type IconName =
  | 'alert'
  | 'arrow-left'
  | 'arrow-right'
  | 'bell'
  | 'book'
  | 'calendar'
  | 'check'
  | 'chevron-right'
  | 'clock'
  | 'close'
  | 'edit'
  | 'eye'
  | 'eye-off'
  | 'grid'
  | 'help'
  | 'home'
  | 'id-card'
  | 'info'
  | 'lock'
  | 'logout'
  | 'menu'
  | 'plus'
  | 'search'
  | 'shield'
  | 'sparkles'
  | 'trash'
  | 'user'
  | 'users';

@Component({
  selector: 'app-icon',
  standalone: true,
  templateUrl: './icon.component.html',
  styles: [
    `
      :host {
        display: inline-flex;
        width: 1em;
        height: 1em;
        flex: 0 0 auto;
      }
      svg {
        width: 100%;
        height: 100%;
      }
    `,
  ],
})
export class IconComponent {
  readonly name = input.required<IconName>();
}
