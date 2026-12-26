import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiFormActions, UiFormGrid } from '@vertyll/ui/form-layout';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiToasts } from '@vertyll/ui/toast';
import { finalize, switchMap } from 'rxjs';
import { API } from '../core/api';
import { Session } from '../core/session/session';
import { Breadcrumb } from '../shared/breadcrumb';
import { FormFailure } from '../shared/form-failure';
import { Refusal } from '../shared/refusal';
import { WayBack } from '../shared/way-back';

const REQUIRED = { first_name: 'validation.firstName.required', last_name: 'validation.lastName.required' };

/** The signed-in person's first and last name. */
@Component({
  selector: 'app-edit-profile-page',
  imports: [
    Breadcrumb,
    FormFailure,
    ReactiveFormsModule,
    TranslatePipe,
    UiButton,
    UiField,
    UiFormActions,
    UiFormGrid,
    UiInput,
    UiPageHeader,
  ],
  templateUrl: './edit-profile-page.html',
  styleUrl: '../shared/narrow-page.css',
})
export class EditProfilePage {
  private readonly http = inject(HttpClient);
  private readonly session = inject(Session);
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);
  private readonly wayBack = inject(WayBack);

  protected readonly saving = signal(false);
  protected readonly refusal = new Refusal();
  private readonly tried = signal(false);

  protected readonly form = new FormGroup({
    first_name: new FormControl(this.session.me()?.first_name ?? '', {
      nonNullable: true,
      validators: Validators.required,
    }),
    last_name: new FormControl(this.session.me()?.last_name ?? '', {
      nonNullable: true,
      validators: Validators.required,
    }),
  });

  protected errorOf(field: 'first_name' | 'last_name'): string | undefined {
    if (!this.tried()) {
      return undefined;
    }
    const key = this.form.controls[field].invalid ? REQUIRED[field] : this.refusal.of(field);
    return key && this.translate.instant(key);
  }

  protected leave(): void {
    this.wayBack.go('/profile');
  }

  protected save(): void {
    this.tried.set(true);
    this.refusal.clear();
    if (this.form.invalid) {
      return;
    }
    this.saving.set(true);
    this.http
      .put(`${API}/users/me/profile`, this.form.getRawValue())
      .pipe(
        switchMap(() => this.session.load()),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => {
          this.toasts.show({ text: this.translate.instant('profile.updated'), tone: 'success' });
          this.leave();
        },
        error: (error: unknown) => this.refusal.take(error),
      });
  }
}
