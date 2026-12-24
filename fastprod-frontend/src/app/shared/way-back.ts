import { Location } from '@angular/common';
import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';

/** The way out of a page with a form: to where the person came from, as they left it. */
@Injectable({ providedIn: 'root' })
export class WayBack {
  private readonly location = inject(Location);
  private readonly router = inject(Router);

  /** @param otherwise - where to go when the page was opened by its address */
  go(otherwise: string): void {
    if (this.router.lastSuccessfulNavigation()?.previousNavigation) {
      this.location.back();
    } else {
      void this.router.navigateByUrl(otherwise);
    }
  }
}
