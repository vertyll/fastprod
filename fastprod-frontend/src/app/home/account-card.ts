import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiCard } from '@vertyll/ui/card';
import { fullName, Person } from '../core/person';
import { PersonPicture } from '../shared/person-picture';
import { Roles } from '../shared/roles';

@Component({
  selector: 'app-account-card',
  imports: [PersonPicture, Roles, RouterLink, TranslatePipe, UiButton, UiCard],
  template: `
    <ui-card [heading]="'home.yourAccount' | translate">
      <a uiButton uiCardEnd size="small" appearance="text" routerLink="/profile">{{ 'nav.profile' | translate }}</a>
      <div class="person">
        <app-person-picture [person]="me()" />
        <div class="about">
          <strong>{{ fullName(me()) }}</strong>
          <span class="email">{{ me().email }}</span>
          <app-roles [roles]="me().roles" />
        </div>
      </div>
    </ui-card>
  `,
  styleUrl: './account-card.css',
})
export class AccountCard {
  readonly me = input.required<Person>();

  protected readonly fullName = fullName;
}
