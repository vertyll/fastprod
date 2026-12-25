import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideTranslateService } from '@ngx-translate/core';
import { UiDialogs } from '@vertyll/ui/dialog';
import { Role } from '../core/session/role';
import { Session } from '../core/session/session';
import { uiTexts } from '../core/ui-texts';
import { EmployeesPage } from './employees-page';

const ADA = {
  id: 2,
  firstName: 'Ada',
  lastName: 'Lovelace',
  email: 'ada@example.com',
  roles: ['USER', 'EMPLOYEE'],
  isVerified: true,
  pictureUrl: null,
};

describe('EmployeesPage', () => {
  async function open(url: string, role: Role = 'ADMIN') {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideTranslateService(),
        uiTexts,
        provideRouter([{ path: 'employees', component: EmployeesPage }]),
      ],
    });
    const http = TestBed.inject(HttpTestingController);
    TestBed.inject(Session).load().subscribe();
    http.expectOne('/api/session').flush({ user: { ...ADA, roles: [role] } });
    const harness = await RouterTestingHarness.create(url);
    const page = () => harness.routeNativeElement!;
    /** The list as it is asked for now, answered with what is given. */
    const answer = async (body: object) => {
      const request = await vi.waitFor(() => http.expectOne(({ url: asked }) => asked === '/api/employees'));
      request.flush(body);
      return Object.fromEntries(request.request.params.keys().map(key => [key, request.request.params.get(key)]));
    };
    return { answer, page, http };
  }

  it('asks for what the address says', async () => {
    const { answer } = await open('/employees?find=ada&role=ADMIN&role=USER&status=verified&sort=-email&page=2');

    expect(await answer({ items: [ADA], pagination: { total: 11, totalPages: 2 } })).toMatchObject({
      page: '1',
      search: 'ada',
      roles: 'ADMIN,USER',
      isVerified: 'true',
      sortBy: 'email',
      sortDirection: 'DESC',
    });
  });

  it('goes back to the last page there is', async () => {
    const { answer } = await open('/employees?page=3');
    await answer({ items: [], pagination: { total: 11, totalPages: 2 } });

    expect(await answer({ items: [ADA], pagination: { total: 11, totalPages: 2 } })).toMatchObject({ page: '1' });
    expect(TestBed.inject(Router).url).toContain('page=2');
  });

  it('lets only an administrator change anything', async () => {
    const { answer, page } = await open('/employees', 'MANAGER');
    await answer({ items: [ADA], pagination: { total: 1, totalPages: 1 } });

    await vi.waitFor(() => expect(page().textContent).toContain('Ada Lovelace'));
    expect(page().textContent).not.toContain('employees.add');
    expect(page().querySelectorAll('ui-table-actions > *')).toHaveLength(1);
  });

  it('lets the others be chosen and deleted together, but not oneself', async () => {
    const { answer, page, http } = await open('/employees');
    const others = [ADA.id + 1, ADA.id + 2].map(id => ({ ...ADA, id }));
    await answer({ items: [ADA, ...others], pagination: { total: 3, totalPages: 1 } });
    await vi.waitFor(() => expect(page().querySelectorAll('tbody input')).toHaveLength(3));
    vi.spyOn(TestBed.inject(UiDialogs), 'confirm').mockResolvedValue(true);

    page().querySelector<HTMLInputElement>('thead input')!.click();
    const rows = [...page().querySelectorAll<HTMLInputElement>('tbody input')];
    await vi.waitFor(() => expect(rows.map(({ checked }) => checked)).toEqual([false, true, true]));
    expect(rows[0]!.disabled).toBe(true);
    page().querySelector<HTMLButtonElement>('ui-table-bar button')!.click();
    await vi.waitFor(() => expect(document.querySelector('[uiMenuItem]')).not.toBeNull());
    document.querySelector<HTMLButtonElement>('[uiMenuItem]')!.click();

    for (const { id } of others) {
      const request = await vi.waitFor(() => http.expectOne(`/api/employees/${id}`));
      expect(request.request.method).toBe('DELETE');
      request.flush(null);
    }
    await answer({ items: [ADA], pagination: { total: 1, totalPages: 1 } });
  });

  it('says that nobody was found', async () => {
    const { answer, page } = await open('/employees?find=nobody');
    await answer({ items: [], pagination: { total: 0, totalPages: 0 } });

    await vi.waitFor(() => expect(page().textContent).toContain('employees.none'));
  });
});
