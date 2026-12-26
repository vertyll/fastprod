import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideTranslateService } from '@ngx-translate/core';
import { Person } from '../core/person';
import { EmployeeForm } from './employee-form';

const TESS: Person = {
  id: '7',
  first_name: 'Tess',
  last_name: 'Tester',
  email: 'tess@example.com',
  roles: ['EMPLOYEE', 'MANAGER'],
  is_verified: true,
  picture_url: null,
};

describe('EmployeeForm', () => {
  const saved = vi.fn();

  async function render(employee?: Person) {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideTranslateService()],
    });
    const fixture = TestBed.createComponent(EmployeeForm);
    fixture.componentRef.setInput('employee', employee);
    fixture.componentInstance.saved.subscribe(saved);
    await fixture.whenStable();
    const element = fixture.nativeElement as HTMLElement;
    return {
      http: TestBed.inject(HttpTestingController),
      settle: () => fixture.whenStable(),
      text: () => element.textContent,
      fill: (field: string, value: string) => {
        const input = element.querySelector<HTMLInputElement>(`[formControlName=${field}]`)!;
        input.value = value;
        input.dispatchEvent(new Event('input'));
      },
      save: () => {
        element.querySelector('form')!.dispatchEvent(new Event('submit'));
        return fixture.whenStable();
      },
      fieldOf: (field: string) => element.querySelector(`[formControlName=${field}]`)!.closest('ui-field')!.textContent,
    };
  }

  beforeEach(() => saved.mockClear());
  afterEach(() => TestBed.inject(HttpTestingController).verify());

  it('says what is missing only once it is to be saved, and sends nothing', async () => {
    const { save, text, fieldOf } = await render();
    expect(text()).not.toContain('validation.');

    await save();

    expect(fieldOf('first_name')).toContain('validation.firstName.required');
    expect(fieldOf('email')).toContain('validation.email.required');
    expect(fieldOf('password')).toContain('validation.password.required');
  });

  it('keeps the password of an employee when none is given', async () => {
    const { http, fill, save } = await render(TESS);
    fill('last_name', 'Changed');

    await save();

    const request = http.expectOne({ method: 'PUT', url: '/api/employees/7' });
    expect(request.request.body).toEqual({
      first_name: 'Tess',
      last_name: 'Changed',
      email: 'tess@example.com',
      role_names: ['EMPLOYEE', 'MANAGER'],
      password: null,
    });
    request.flush({});
    expect(saved).toHaveBeenCalledOnce();
  });

  it('asks for the same password twice', async () => {
    const { fill, save, fieldOf } = await render(TESS);
    fill('password', 'long enough');
    fill('repeated', 'another one');

    await save();

    expect(fieldOf('repeated')).toContain('validation.password.mismatch');
  });

  it('says at the email that it is taken', async () => {
    const { http, save, settle, fieldOf } = await render(TESS);
    await save();

    http
      .expectOne('/api/employees/7')
      .flush({ code: 'errors.user.emailTaken' }, { status: 400, statusText: 'Bad Request' });
    await settle();

    expect(fieldOf('email')).toContain('errors.user.emailTaken');
    expect(saved).not.toHaveBeenCalled();
  });
});
