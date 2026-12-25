import { Component, computed, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiBadge } from '@vertyll/ui/badge';
import { Role, ROLES } from '../core/session/role';

/** The roles of a person, side by side. */
@Component({
  selector: 'app-roles',
  imports: [TranslatePipe, UiBadge],
  template: `
    @for (role of sorted(); track role) {
      <ui-badge>{{ 'roles.' + role | translate }}</ui-badge>
    } @empty {
      -
    }
  `,
  styles: `
    :host {
      display: flex;
      gap: 0.25rem;
    }
  `,
})
export class Roles {
  readonly roles = input.required<Role[]>();

  /** In one order for everybody: the back end sends a set. */
  protected readonly sorted = computed(() => ROLES.filter(role => this.roles().includes(role)));
}
