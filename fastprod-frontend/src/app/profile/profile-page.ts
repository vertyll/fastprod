import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroPencilSquare } from '@ng-icons/heroicons/outline';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiAvatarPicker } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiCard } from '@vertyll/ui/card';
import { UiDialogs } from '@vertyll/ui/dialog';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiScrollArea } from '@vertyll/ui/scroll-area';
import { UiTable } from '@vertyll/ui/table';
import { finalize, switchMap } from 'rxjs';
import { API } from '../core/api';
import { ErrorMessages } from '../core/errors/error-messages';
import { KeycloakAccount, SecondFactor } from '../core/keycloak';
import { fullName } from '../core/person';
import { Session } from '../core/session/session';
import { Picture } from '../shared/picture';
import { Roles } from '../shared/roles';
import { Verified } from '../shared/verified';
import { CropPicture } from './crop-picture';

/** The signed-in person's own data, picture, and the ways to their password and second factor on Keycloak's pages. */
@Component({
  selector: 'app-profile-page',
  imports: [
    NgIcon,
    Roles,
    RouterLink,
    TranslatePipe,
    UiAvatarPicker,
    UiButton,
    UiCard,
    UiPageHeader,
    UiScrollArea,
    UiTable,
    Verified,
  ],
  viewProviders: [provideIcons({ heroPencilSquare })],
  templateUrl: './profile-page.html',
  styleUrls: ['./profile-page.css', '../shared/narrow-page.css', '../shared/details-table.css'],
})
export class ProfilePage {
  private readonly http = inject(HttpClient);
  private readonly session = inject(Session);
  private readonly dialogs = inject(UiDialogs);
  private readonly translate = inject(TranslateService);
  private readonly errors = inject(ErrorMessages);

  protected readonly account = inject(KeycloakAccount);
  protected readonly me = this.session.me;
  protected readonly name = computed(() => {
    const me = this.me();
    return me ? fullName(me) : '';
  });
  protected readonly secondFactor = signal<SecondFactor | null>(null);
  protected readonly removing = signal(false);

  constructor() {
    this.account.secondFactor().subscribe(factor => this.secondFactor.set(factor));
  }

  protected showPicture(url: string): void {
    this.dialogs.open(Picture, { data: { name: this.name(), url }, width: '40rem' });
  }

  protected changePicture(file: File): void {
    this.dialogs.open(CropPicture, { data: file });
  }

  protected async removePicture(): Promise<void> {
    const confirmed = await this.dialogs.confirm({
      heading: this.translate.instant('profile.picture.delete'),
      text: this.translate.instant('profile.picture.deleteConfirm'),
      confirmLabel: this.translate.instant('common.delete'),
      cancelLabel: this.translate.instant('common.cancel'),
      tone: 'danger',
    });
    if (confirmed) {
      this.removing.set(true);
      this.http
        .delete(`${API}/users/me/picture`)
        .pipe(
          switchMap(() => this.session.load()),
          finalize(() => this.removing.set(false)),
        )
        .subscribe({ error: (error: unknown) => this.errors.show(error) });
    }
  }
}
