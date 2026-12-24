import { Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiStatus } from '@vertyll/ui/status';

/** Whether a person has confirmed their email address. */
@Component({
  selector: 'app-verified',
  imports: [TranslatePipe, UiStatus],
  template: `
    <ui-status [tone]="verified() ? 'success' : 'warning'">
      {{ (verified() ? 'common.verified' : 'common.notVerified') | translate }}
    </ui-status>
  `,
})
export class Verified {
  readonly verified = input.required<boolean>();
}
