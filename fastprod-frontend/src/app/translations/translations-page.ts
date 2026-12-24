import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroEllipsisVertical, heroPencilSquare } from '@ng-icons/heroicons/outline';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiBadge } from '@vertyll/ui/badge';
import { UiButton } from '@vertyll/ui/button';
import { UiCheckbox } from '@vertyll/ui/choice';
import { UiDialogs } from '@vertyll/ui/dialog';
import { UiEmptyState } from '@vertyll/ui/empty-state';
import { UiFilter, UiFilterBar } from '@vertyll/ui/filter';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiLoading } from '@vertyll/ui/loading';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { queryListSignal, querySignal } from '@vertyll/ui/router';
import { UiScrollArea } from '@vertyll/ui/scroll-area';
import {
  rowSelection,
  UiTable,
  UiTableActions,
  UiTableBar,
  UiTableCell,
  UiTableRow,
  UiTableSticky,
} from '@vertyll/ui/table';
import { UiToasts } from '@vertyll/ui/toast';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { firstValueFrom } from 'rxjs';
import { API } from '../core/api';
import { ErrorMessages } from '../core/errors/error-messages';
import { LanguageChoice } from '../core/i18n/language-choice';
import { latest } from '../shared/latest';
import { pageQuery } from '../shared/list-query';
import { LoadFailure } from '../shared/load-failure';
import { Paginator } from '../shared/paginator';
import { RowsSkeleton } from '../shared/rows-skeleton';
import { SearchField } from '../shared/search-field';
import { EditTranslation } from './edit-translation';
import { matching, Translation } from './translation';

const CHANGED = 'changed';

/** The texts of the application, which an administrator may word differently. */
@Component({
  selector: 'app-translations-page',
  imports: [
    LoadFailure,
    NgIcon,
    Paginator,
    RowsSkeleton,
    SearchField,
    TranslatePipe,
    UiBadge,
    UiButton,
    UiCheckbox,
    UiEmptyState,
    UiFilter,
    UiFilterBar,
    UiLoading,
    UiMenu,
    UiMenuItem,
    UiMenuTrigger,
    UiPageHeader,
    UiScrollArea,
    UiTable,
    UiTableActions,
    UiTableBar,
    UiTableCell,
    UiTableRow,
    UiTableSticky,
    UiTooltip,
  ],
  viewProviders: [provideIcons({ heroEllipsisVertical, heroPencilSquare })],
  templateUrl: './translations-page.html',
  styleUrl: './translations-page.css',
})
export class TranslationsPage {
  private readonly http = inject(HttpClient);
  private readonly dialogs = inject(UiDialogs);
  private readonly toasts = inject(UiToasts);
  private readonly errors = inject(ErrorMessages);
  private readonly language = inject(LanguageChoice);
  private readonly translate = inject(TranslateService);

  protected readonly find = querySignal('find', { replaceUrl: true });
  protected readonly show = queryListSignal('show', { isValid: value => value === CHANGED });
  protected readonly paging = pageQuery();
  protected readonly showOptions = computed(() => [
    { value: CHANGED, label: this.translate.instant('translations.customized') as string },
  ]);

  /** All at once: the catalogue is bounded by the code, and the page searches it in both languages as one types. */
  protected readonly resource = httpResource<Translation[]>(() => `${API}/admin/translations`);
  private readonly all = latest(this.resource);
  protected readonly found = computed(() => {
    const all = this.all();
    return all && matching(all, this.find(), this.show().length > 0);
  });
  protected readonly rows = computed(() => {
    const [found = [], size] = [this.found(), this.paging.size()];
    const page = Math.min(this.paging.page(), Math.max(1, Math.ceil(found.length / size)));
    return found.slice((page - 1) * size, page * size);
  });

  /** Only a changed text has a default to go back to. */
  protected readonly changed = computed(() =>
    this.rows()
      .filter(({ customized }) => customized)
      .map(({ key }) => key),
  );
  protected readonly selection = rowSelection(this.changed);

  protected search(text: string): void {
    if (text !== this.find()) {
      this.find.set(text);
      this.paging.set(1);
    }
  }

  protected choose(show: readonly string[]): void {
    this.show.set(show);
    this.paging.set(1);
  }

  protected edit(translation: Translation): void {
    this.dialogs.open<boolean>(EditTranslation, { data: translation, width: '40rem' }).closed.subscribe(changed => {
      if (changed) {
        this.resource.reload();
      }
    });
  }

  /** Asks once, then gives the chosen texts back their defaults, one after another up to the first refusal. */
  protected async restoreChosen(): Promise<void> {
    const keys = [...this.selection.ids()];
    const confirmed = await this.dialogs.confirm({
      heading: this.translate.instant('translations.resetChosen.title'),
      text: this.translate.instant('translations.resetChosen.confirm', { count: keys.length }),
      confirmLabel: this.translate.instant('translations.reset'),
      cancelLabel: this.translate.instant('common.cancel'),
    });
    if (!confirmed) {
      return;
    }
    try {
      for (const key of keys) {
        await firstValueFrom(this.http.delete(`${API}/admin/translations/${encodeURIComponent(key)}/customization`));
      }
      this.toasts.show({ text: this.translate.instant('translations.resetChosen.done'), tone: 'success' });
    } catch (error) {
      this.errors.show(error);
    }
    // Those before a refusal are back at their defaults too.
    this.language.reload().subscribe();
    this.resource.reload();
  }
}
