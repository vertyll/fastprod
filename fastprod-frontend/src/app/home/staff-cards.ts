import { httpResource } from '@angular/common/http';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiCard } from '@vertyll/ui/card';
import { UiList, UiListAction, UiListItem } from '@vertyll/ui/list';
import { UiSkeleton } from '@vertyll/ui/skeleton';
import { UiStat } from '@vertyll/ui/stat';
import { API } from '../core/api';
import { fullName, Person } from '../core/person';
import { LoadFailure } from '../shared/load-failure';
import { CountedPageOf, WITH_TOTAL } from '../shared/page-of';

/** How many people there are, how many have not confirmed their email, and who came last. */
@Component({
  selector: 'app-staff-cards',
  imports: [
    LoadFailure,
    RouterLink,
    TranslatePipe,
    UiAvatar,
    UiButton,
    UiCard,
    UiList,
    UiListAction,
    UiListItem,
    UiSkeleton,
    UiStat,
  ],
  templateUrl: './staff-cards.html',
  styleUrl: './staff-cards.css',
})
export class StaffCards {
  protected readonly fullName = fullName;
  protected readonly newest = httpResource<CountedPageOf<Person>>(() => ({
    url: `${API}/employees`,
    headers: WITH_TOTAL,
    params: { limit: 5, sort: '-created_at' },
  }));
  protected readonly unverified = httpResource<CountedPageOf<Person>>(() => ({
    url: `${API}/employees`,
    headers: WITH_TOTAL,
    params: { limit: 1, is_verified: false },
  }));
}
