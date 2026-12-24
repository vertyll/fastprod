import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiToaster } from '@vertyll/ui/toast';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, TranslatePipe, UiToaster],
  template: `
    <router-outlet />
    <ui-toaster [dismissLabel]="'common.close' | translate" />
  `,
})
export class App {}
