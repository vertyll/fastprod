import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiBreadcrumb, UiBreadcrumbItem } from '@vertyll/ui/breadcrumb';
import { UiLink } from '@vertyll/ui/typography';

/** A page above the one shown. */
export interface PageAbove {
  readonly path: string;
  readonly name: string;
}

/** The way to a page under a list or another page, over its heading. The names are already translated. */
@Component({
  selector: 'app-breadcrumb',
  imports: [RouterLink, TranslatePipe, UiBreadcrumb, UiBreadcrumbItem, UiLink],
  template: `
    <ui-breadcrumb [label]="'nav.breadcrumb' | translate">
      @for (page of above(); track page.path) {
        <ui-breadcrumb-item>
          <a uiLink underline="hover" [routerLink]="page.path">{{ page.name }}</a>
        </ui-breadcrumb-item>
      }
      <ui-breadcrumb-item>
        <span aria-current="page">{{ page() }}</span>
      </ui-breadcrumb-item>
    </ui-breadcrumb>
  `,
})
export class Breadcrumb {
  readonly above = input.required<readonly PageAbove[]>();
  readonly page = input.required<string>();
}
