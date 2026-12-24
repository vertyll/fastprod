import { httpResource } from '@angular/common/http';
import { Component, inject, input } from '@angular/core';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiSkeleton } from '@vertyll/ui/skeleton';
import { UiToasts } from '@vertyll/ui/toast';
import { API } from '../core/api';
import { fullName, Person } from '../core/person';
import { Breadcrumb } from '../shared/breadcrumb';
import { latest } from '../shared/latest';
import { LoadFailure } from '../shared/load-failure';
import { WayBack } from '../shared/way-back';
import { EmployeeForm } from './employee-form';

/** Adds an employee, or changes the one the address names. */
@Component({
  selector: 'app-edit-employee-page',
  imports: [Breadcrumb, EmployeeForm, LoadFailure, TranslatePipe, UiPageHeader, UiSkeleton],
  templateUrl: './edit-employee-page.html',
  styleUrl: '../shared/narrow-page.css',
})
export class EditEmployeePage {
  private readonly wayBack = inject(WayBack);
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);

  /** From the address; none for a new employee. */
  readonly id = input<string>();

  protected readonly fullName = fullName;
  protected readonly resource = httpResource<Person>(() => {
    const id = this.id();
    return id && `${API}/employees/${encodeURIComponent(id)}`;
  });
  protected readonly employee = latest(this.resource);

  protected leave(done?: string): void {
    if (done) {
      this.toasts.show({ text: this.translate.instant(done), tone: 'success' });
    }
    const id = this.id();
    this.wayBack.go(id ? `/employees/${id}` : '/employees');
  }
}
