import { Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiText } from '@vertyll/ui/typography';
import { Message } from '../core/errors/api-error';

/** Says under a form why it could not be sent. */
@Component({
  selector: 'app-form-failure',
  imports: [TranslatePipe, UiText],
  template: `
    @if (failure(); as failure) {
      <p uiText tone="danger" role="alert">{{ failure.code | translate: failure.args }}</p>
    }
  `,
  styles: `
    p {
      margin: 0;
    }
  `,
})
export class FormFailure {
  readonly failure = input.required<Message | undefined>();
}
