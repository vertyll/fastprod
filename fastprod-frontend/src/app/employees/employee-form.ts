import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, input, OnInit, output, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiFormActions, UiFormGrid, UiFormSection, UiFormWide } from '@vertyll/ui/form-layout';
import { UiSelect } from '@vertyll/ui/select';
import { finalize, of, switchMap } from 'rxjs';
import { API } from '../core/api';
import { messageOf } from '../core/errors/api-error';
import { Person } from '../core/person';
import { Role } from '../core/session/role';
import { Session } from '../core/session/session';
import { FormFailure } from '../shared/form-failure';
import { Refusal } from '../shared/refusal';

/** As short as the realm's password policy allows. */
const SHORTEST_PASSWORD = 8;

/** The roles an administrator gives; `USER` is what a person who signed up by themselves has. */
const GIVEN_ROLES: readonly Role[] = ['EMPLOYEE', 'MANAGER', 'ADMIN'];

/** What the back end says of the whole request that belongs to the email. */
const EMAIL_TAKEN = 'errors.user.emailTaken';

/** What the keys of the messages call a field whose name in the API is written otherwise. */
const NAMES_IN_KEYS: Partial<Record<Field, string>> = {
  first_name: 'firstName',
  last_name: 'lastName',
  role_names: 'roles',
};

type Field = 'first_name' | 'last_name' | 'email' | 'role_names' | 'password' | 'repeated';

function sameTwice(form: AbstractControl): ValidationErrors | null {
  const { password, repeated } = form.value as { password: string; repeated: string };
  return password === repeated ? null : { mismatch: true };
}

/** The data of a new employee, or of the given one. */
@Component({
  selector: 'app-employee-form',
  imports: [
    FormFailure,
    ReactiveFormsModule,
    TranslatePipe,
    UiButton,
    UiField,
    UiFormActions,
    UiFormGrid,
    UiFormSection,
    UiFormWide,
    UiInput,
    UiSelect,
  ],
  templateUrl: './employee-form.html',
})
export class EmployeeForm implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly translate = inject(TranslateService);
  private readonly session = inject(Session);

  readonly employee = input<Person>();

  /** The back end has kept the data. */
  readonly saved = output();
  readonly cancelled = output();

  protected readonly roles = computed(() =>
    [...new Set([...GIVEN_ROLES, ...(this.employee()?.roles ?? [])])].map(role => ({
      value: role as string,
      label: this.translate.instant(`roles.${role}`) as string,
    })),
  );

  protected readonly saving = signal(false);
  protected readonly refusal = new Refusal();
  private readonly tried = signal(false);

  protected readonly form = new FormGroup(
    {
      first_name: new FormControl('', { nonNullable: true, validators: Validators.required }),
      last_name: new FormControl('', { nonNullable: true, validators: Validators.required }),
      email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
      role_names: new FormControl<readonly string[]>(['EMPLOYEE'], {
        nonNullable: true,
        validators: Validators.required,
      }),
      password: new FormControl('', { nonNullable: true, validators: Validators.minLength(SHORTEST_PASSWORD) }),
      repeated: new FormControl('', { nonNullable: true }),
    },
    { validators: sameTwice },
  );

  ngOnInit(): void {
    const employee = this.employee();
    if (employee) {
      const { first_name, last_name, email, roles } = employee;
      this.form.patchValue({ first_name, last_name, email, role_names: roles });
    } else {
      this.form.controls.password.addValidators(Validators.required);
      this.form.controls.password.updateValueAndValidity();
    }
  }

  /** What is wrong with a field, once the person has tried to save: here at once, or as the back end says. */
  protected errorOf(field: Field): string | undefined {
    const key = this.tried() ? (this.wrong(field) ?? this.refusal.of(field)) : undefined;
    return key && this.translate.instant(key, { min: SHORTEST_PASSWORD });
  }

  protected save(): void {
    this.tried.set(true);
    this.refusal.clear();
    if (this.form.invalid) {
      return;
    }
    const { first_name, last_name, email, role_names, password } = this.form.getRawValue();
    const body = { first_name, last_name, email, role_names, password: password || null };
    const employee = this.employee();
    this.saving.set(true);
    (employee ? this.http.put(`${API}/employees/${employee.id}`, body) : this.http.post(`${API}/employees`, body))
      .pipe(
        // An administrator may change their own account.
        switchMap(() => (employee?.id === this.session.me()?.id ? this.session.load() : of(null))),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => this.saved.emit(),
        error: (error: unknown) => {
          const taken = messageOf(error).code === EMAIL_TAKEN;
          this.refusal.take(error, taken ? { email: EMAIL_TAKEN } : undefined);
        },
      });
  }

  private wrong(field: Field): string | undefined {
    if (field === 'repeated') {
      return this.form.hasError('mismatch') ? 'validation.password.mismatch' : undefined;
    }
    const { errors } = this.form.controls[field];
    if (errors?.['required']) {
      return `validation.${NAMES_IN_KEYS[field] ?? field}.required`;
    }
    if (errors?.['email']) {
      return 'validation.email.invalid';
    }
    return errors?.['minlength'] ? 'validation.password.minLength' : undefined;
  }
}
