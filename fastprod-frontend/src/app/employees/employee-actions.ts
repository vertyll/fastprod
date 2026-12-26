import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { UiDialogs } from '@vertyll/ui/dialog';
import { UiToasts } from '@vertyll/ui/toast';
import { firstValueFrom } from 'rxjs';
import { API } from '../core/api';
import { MessageArgs } from '../core/errors/api-error';
import { ErrorMessages } from '../core/errors/error-messages';
import { fullName, Person } from '../core/person';
import { Session } from '../core/session/session';

/** What an administrator does with an employee. */
@Injectable({ providedIn: 'root' })
export class EmployeeActions {
  private readonly http = inject(HttpClient);
  private readonly dialogs = inject(UiDialogs);
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);
  private readonly errors = inject(ErrorMessages);
  private readonly session = inject(Session);

  /** A manager only looks. */
  readonly allowed = computed(() => this.session.hasAnyRole('ADMIN'));

  /** Asks first, and answers whether the employee is gone. */
  async delete(employee: Person): Promise<boolean> {
    if (!(await this.confirm('employees.delete', { name: fullName(employee) }))) {
      return false;
    }
    try {
      await firstValueFrom(this.http.delete(`${API}/employees/${employee.id}`));
    } catch (error) {
      this.errors.show(error);
      return false;
    }
    this.toasts.show({ text: this.translate.instant('employees.delete.success'), tone: 'success' });
    return true;
  }

  /** Asks once, deletes them one after another up to the first refusal, and answers whether anybody is gone. */
  async deleteAll(ids: readonly string[]): Promise<boolean> {
    if (!(await this.confirm('employees.deleteChosen', { count: ids.length }))) {
      return false;
    }
    let count = 0;
    try {
      for (const id of ids) {
        await firstValueFrom(this.http.delete(`${API}/employees/${id}`));
        count++;
      }
    } catch (error) {
      this.errors.show(error);
    }
    if (count) {
      this.toasts.show({ text: this.translate.instant('employees.deleteChosen.success', { count }), tone: 'success' });
    }
    return count > 0;
  }

  /** @param key - what the texts of the question begin with in the catalogue */
  private confirm(key: string, args: MessageArgs): Promise<boolean> {
    return this.dialogs.confirm({
      heading: this.translate.instant(`${key}.title`),
      text: this.translate.instant(`${key}.confirm`, args),
      confirmLabel: this.translate.instant('common.delete'),
      cancelLabel: this.translate.instant('common.cancel'),
      tone: 'danger',
    });
  }
}
