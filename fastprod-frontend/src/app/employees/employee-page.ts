import { httpResource } from '@angular/common/http';
import { Component, effect, inject, input } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroPencilSquare, heroTrash } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiScrollArea } from '@vertyll/ui/scroll-area';
import { UiSkeleton } from '@vertyll/ui/skeleton';
import { UiTable } from '@vertyll/ui/table';
import { UiHeading, UiLink } from '@vertyll/ui/typography';
import { API } from '../core/api';
import { PageTitle } from '../core/page-title';
import { fullName, Person } from '../core/person';
import { Breadcrumb } from '../shared/breadcrumb';
import { latest } from '../shared/latest';
import { LoadFailure } from '../shared/load-failure';
import { PersonPicture } from '../shared/person-picture';
import { Roles } from '../shared/roles';
import { Verified } from '../shared/verified';
import { EmployeeActions } from './employee-actions';

/** One employee, with what may be done about them. */
@Component({
  selector: 'app-employee-page',
  imports: [
    Breadcrumb,
    LoadFailure,
    NgIcon,
    PersonPicture,
    Roles,
    RouterLink,
    TranslatePipe,
    UiButton,
    UiHeading,
    UiLink,
    UiPageHeader,
    UiScrollArea,
    UiSkeleton,
    UiTable,
    Verified,
  ],
  viewProviders: [provideIcons({ heroPencilSquare, heroTrash })],
  templateUrl: './employee-page.html',
  styleUrls: ['./employee-page.css', '../shared/narrow-page.css', '../shared/details-table.css'],
})
export class EmployeePage {
  private readonly router = inject(Router);
  private readonly title = inject(PageTitle);

  /** From the address. */
  readonly id = input.required<string>();

  protected readonly actions = inject(EmployeeActions);
  protected readonly fullName = fullName;
  protected readonly resource = httpResource<Person>(() => `${API}/employees/${encodeURIComponent(this.id())}`);
  protected readonly employee = latest(this.resource);

  constructor() {
    effect(() => this.name(this.employee()));
  }

  protected async delete(employee: Person): Promise<void> {
    if (await this.actions.delete(employee)) {
      await this.router.navigateByUrl('/employees');
    }
  }

  private name(employee: Person | undefined): void {
    if (employee) {
      this.title.show(fullName(employee));
    }
  }
}
