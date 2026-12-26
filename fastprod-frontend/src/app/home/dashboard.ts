import { Component, computed, inject, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiPageHeader } from '@vertyll/ui/layout';
import { Person } from '../core/person';
import { Session } from '../core/session/session';
import { AccountCard } from './account-card';
import { StaffCards } from './staff-cards';

/** What a signed-in person sees first: their account, and the staff for those who look after it. */
@Component({
  selector: 'app-dashboard',
  imports: [AccountCard, StaffCards, TranslatePipe, UiPageHeader],
  template: `
    <ui-page-header [heading]="'home.greeting' | translate: { name: me().first_name }">
      {{ 'home.today' | translate }}
    </ui-page-header>
    @if (looksAfterStaff()) {
      <app-staff-cards />
    }
    <app-account-card [me]="me()" />
  `,
  styles: `
    :host {
      display: grid;
      grid-template-columns: minmax(0, 1fr);
      gap: 1rem;
    }
  `,
})
export class Dashboard {
  private readonly session = inject(Session);

  readonly me = input.required<Person>();

  protected readonly looksAfterStaff = computed(() => this.session.hasAnyRole('ADMIN', 'MANAGER'));
}
