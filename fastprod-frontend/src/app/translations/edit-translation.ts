import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiToasts } from '@vertyll/ui/toast';
import { finalize, Observable, switchMap } from 'rxjs';
import { API } from '../core/api';
import { LanguageChoice } from '../core/i18n/language-choice';
import { FormFailure } from '../shared/form-failure';
import { Refusal } from '../shared/refusal';
import { LocalizedText, Translation } from './translation';

/** Words one text in both languages, or gives it back its default; closes with `true` once it is kept. */
@Component({
  selector: 'app-edit-translation',
  imports: [FormFailure, ReactiveFormsModule, TranslatePipe, UiButton, UiDialog, UiField, UiInput],
  templateUrl: './edit-translation.html',
  styleUrl: './edit-translation.css',
})
export class EditTranslation {
  private readonly http = inject(HttpClient);
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);
  private readonly language = inject(LanguageChoice);

  protected readonly dialog = inject<DialogRef<boolean>>(DialogRef);
  protected readonly translation = inject<Translation>(DIALOG_DATA);
  protected readonly example = '{count, plural, one {# item} other {# items}}';
  protected readonly languages = [
    { code: 'pl', label: 'translations.polish' },
    { code: 'en', label: 'translations.english' },
  ] as const;

  protected readonly saving = signal(false);
  protected readonly resetting = signal(false);
  protected readonly refusal = new Refusal();
  private readonly tried = signal(false);

  protected readonly form = new FormGroup({
    pl: new FormControl(this.translation.messages.pl, { nonNullable: true, validators: Validators.required }),
    en: new FormControl(this.translation.messages.en, { nonNullable: true, validators: Validators.required }),
  });

  private readonly url = `${API}/admin/translations/${encodeURIComponent(this.translation.key)}`;

  protected errorOf(language: keyof LocalizedText): string | undefined {
    if (!this.tried()) {
      return undefined;
    }
    const key = this.form.controls[language].invalid
      ? 'validation.translation.required'
      : this.refusal.of(`messages.${language}`);
    return key && this.translate.instant(key);
  }

  protected save(): void {
    this.tried.set(true);
    if (this.form.valid) {
      this.saving.set(true);
      this.keep(this.http.put(this.url, { messages: this.form.getRawValue() }), 'translations.saved');
    }
  }

  protected reset(): void {
    this.resetting.set(true);
    this.keep(this.http.delete(`${this.url}/customization`), 'translations.resetDone');
  }

  private keep(change: Observable<unknown>, done: string): void {
    this.refusal.clear();
    change
      .pipe(
        switchMap(() => this.language.reload()),
        finalize(() => {
          this.saving.set(false);
          this.resetting.set(false);
        }),
      )
      .subscribe({
        next: () => {
          this.dialog.close(true);
          this.toasts.show({ text: this.translate.instant(done), tone: 'success' });
        },
        error: (error: unknown) => this.refusal.take(error),
      });
  }
}
