import { Component, effect, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiToasts } from '@vertyll/ui/toast';
import { UiHeading, UiLink } from '@vertyll/ui/typography';
import { KeycloakPages } from '../core/keycloak';
import { Session } from '../core/session/session';
import { Dashboard } from './dashboard';

/** The first page: the way in for a visitor, the dashboard for a signed-in person. */
@Component({
  selector: 'app-home-page',
  imports: [Dashboard, RouterLink, TranslatePipe, UiButton, UiHeading, UiLink],
  templateUrl: './home-page.html',
  styleUrl: './home-page.css',
})
export class HomePage {
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);

  /** `failed` in the address when the back end could not complete the sign-in. */
  readonly login = input<string>();

  protected readonly session = inject(Session);
  protected readonly pages = inject(KeycloakPages);

  constructor() {
    effect(() => this.tellOfFailure(this.login()));
  }

  private tellOfFailure(login: string | undefined): void {
    if (login === 'failed') {
      this.toasts.show({ text: this.translate.instant('errors.auth.signInFailed'), tone: 'danger' });
    }
  }
}
