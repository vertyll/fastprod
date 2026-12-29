import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiEmptyState } from '@vertyll/ui/empty-state';

const PAGE = 'errors.page.notFound';

/** Says that there is nothing at this address, and leads back to the first page. */
@Component({
  selector: 'app-not-found',
  imports: [RouterLink, TranslatePipe, UiButton, UiEmptyState],
  template: `
    <ui-empty-state [level]="1" [heading]="heading() | translate">
      <p>{{ 'errors.page.notFoundHint' | translate }}</p>
      <a uiButton routerLink="/">{{ 'errors.page.home' | translate }}</a>
    </ui-empty-state>
  `,
})
export class NotFound {
  /** What is missing, as a key of the catalogue. The router, binding a route's inputs, gives `undefined` for none. */
  readonly heading = input(PAGE, { transform: (key: string | undefined) => key ?? PAGE });
}
