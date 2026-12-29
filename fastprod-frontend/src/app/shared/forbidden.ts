import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiEmptyState } from '@vertyll/ui/empty-state';

/** Says that the person's roles do not open this page, and leads back to the first one. */
@Component({
  selector: 'app-forbidden',
  imports: [RouterLink, TranslatePipe, UiButton, UiEmptyState],
  template: `
    <ui-empty-state [level]="1" [heading]="'errors.page.forbidden' | translate">
      <p>{{ 'errors.page.forbiddenHint' | translate }}</p>
      <a uiButton routerLink="/">{{ 'errors.page.home' | translate }}</a>
    </ui-empty-state>
  `,
})
export class Forbidden {}
