import { Component, computed, inject, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiDialogs } from '@vertyll/ui/dialog';
import { fullName, Person } from '../core/person';
import { Picture } from './picture';

/** A person's picture, which opens as large as it is kept; their initials when there is none. */
@Component({
  selector: 'app-person-picture',
  imports: [TranslatePipe, UiAvatar],
  template: `
    @if (url(); as url) {
      <button type="button" [attr.aria-label]="'picture.show' | translate" (click)="show(url)">
        <ui-avatar decorative [name]="name()" [src]="url" />
      </button>
    } @else {
      <ui-avatar decorative [name]="name()" />
    }
  `,
  styleUrl: './person-picture.css',
})
export class PersonPicture {
  private readonly dialogs = inject(UiDialogs);

  readonly person = input.required<Pick<Person, 'first_name' | 'last_name' | 'picture_url'>>();

  protected readonly name = computed(() => fullName(this.person()));
  protected readonly url = computed(() => this.person().picture_url);

  protected show(url: string): void {
    this.dialogs.open(Picture, { data: { name: this.name(), url }, width: '40rem' });
  }
}
