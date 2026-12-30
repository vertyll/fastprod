import { httpResource } from '@angular/common/http';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  heroArrowPath,
  heroEllipsisVertical,
  heroEye,
  heroPencilSquare,
  heroPlus,
  heroTrash,
} from '@ng-icons/heroicons/outline';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiCheckbox } from '@vertyll/ui/choice';
import { UiEmptyState } from '@vertyll/ui/empty-state';
import { UiFilter, UiFilterBar } from '@vertyll/ui/filter';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiLoading } from '@vertyll/ui/loading';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { UiPullToRefresh } from '@vertyll/ui/pull-to-refresh';
import { queryListSignal, querySignal } from '@vertyll/ui/router';
import { UiScrollArea } from '@vertyll/ui/scroll-area';
import {
  rowSelection,
  UiSort,
  UiTable,
  UiTableActions,
  UiTableBar,
  UiTableCell,
  UiTableRow,
  UiTableSort,
  UiTableSticky,
} from '@vertyll/ui/table';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { UiLink } from '@vertyll/ui/typography';
import { API } from '../core/api';
import { fullName, Person } from '../core/person';
import { ROLES } from '../core/session/role';
import { Session } from '../core/session/session';
import { latest } from '../shared/latest';
import { cursorQuery, formatSort, sortQuery } from '../shared/list-query';
import { LoadFailure } from '../shared/load-failure';
import { CountedPageOf, WITH_TOTAL } from '../shared/page-of';
import { Paginator } from '../shared/paginator';
import { Roles } from '../shared/roles';
import { RowsSkeleton } from '../shared/rows-skeleton';
import { SearchField } from '../shared/search-field';
import { Verified } from '../shared/verified';
import { EmployeeActions } from './employee-actions';

const STATUSES: ReadonlySet<string> = new Set(['verified', 'unverified']);

/** The people of the company, narrowed, sorted and a page at a time, as the address says. */
@Component({
  selector: 'app-employees-page',
  imports: [
    LoadFailure,
    NgIcon,
    Paginator,
    Roles,
    RouterLink,
    RowsSkeleton,
    SearchField,
    TranslatePipe,
    UiAvatar,
    UiButton,
    UiCheckbox,
    UiEmptyState,
    UiFilter,
    UiFilterBar,
    UiLink,
    UiLoading,
    UiMenu,
    UiMenuItem,
    UiMenuTrigger,
    UiPageHeader,
    UiPullToRefresh,
    UiScrollArea,
    UiTable,
    UiTableActions,
    UiTableBar,
    UiTableCell,
    UiTableRow,
    UiTableSort,
    UiTableSticky,
    UiTooltip,
    Verified,
  ],
  viewProviders: [
    provideIcons({ heroArrowPath, heroEllipsisVertical, heroEye, heroPencilSquare, heroPlus, heroTrash }),
  ],
  templateUrl: './employees-page.html',
  styleUrl: './employees-page.css',
})
export class EmployeesPage {
  private readonly translate = inject(TranslateService);

  protected readonly actions = inject(EmployeeActions);
  protected readonly session = inject(Session);
  protected readonly fullName = fullName;

  protected readonly find = querySignal('find', { replaceUrl: true });
  protected readonly roles = queryListSignal('role', {
    isValid: value => (ROLES as readonly string[]).includes(value),
  });
  protected readonly status = queryListSignal('status', { isValid: value => STATUSES.has(value) });
  protected readonly sorting = sortQuery(['first_name', 'email']);
  protected readonly paging = cursorQuery(() => this.page());

  protected readonly roleOptions = computed(() =>
    ROLES.map(role => ({ value: role as string, label: this.translate.instant(`roles.${role}`) as string })),
  );
  protected readonly statusOptions = computed(() => [
    { value: 'verified', label: this.translate.instant('common.verified') as string },
    { value: 'unverified', label: this.translate.instant('common.notVerified') as string },
  ]);

  protected readonly employees = httpResource<CountedPageOf<Person>>(() => {
    const sort = formatSort(this.sorting.sort());
    const status = this.status()[0];
    return {
      url: `${API}/employees`,
      headers: WITH_TOTAL,
      params: {
        ...this.paging.params(),
        ...(sort && { sort }),
        ...(this.find().trim() && { q: this.find().trim() }),
        ...(this.roles().length && { roles: this.roles().join(',') }),
        ...(status && { is_verified: status === 'verified' }),
      },
    };
  });
  protected readonly page = latest(this.employees);

  /** Everybody on the page but oneself, so no one deletes their own account along with the others. */
  protected readonly selection = rowSelection(
    computed(() => (this.page()?.items ?? []).map(({ id }) => id).filter(id => id !== this.session.me()?.id)),
  );

  protected search(text: string): void {
    if (text !== this.find()) {
      this.narrow(() => this.find.set(text));
    }
  }

  /** Changes what the list shows, from its first page. */
  protected narrow(change: () => void): void {
    change();
    this.paging.set(1);
  }

  protected sort(sort: UiSort | null): void {
    this.narrow(() => this.sorting.set(sort));
  }

  protected async delete(employee: Person): Promise<void> {
    if (await this.actions.delete(employee)) {
      this.employees.reload();
    }
  }

  protected async deleteChosen(): Promise<void> {
    if (await this.actions.deleteAll([...this.selection.ids()])) {
      this.employees.reload();
    }
  }
}
