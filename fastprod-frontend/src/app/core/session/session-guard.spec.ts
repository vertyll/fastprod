import { Location } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { KeycloakPages } from '../keycloak';
import { Role } from './role';
import { Session } from './session';
import { sessionGuard } from './session-guard';

@Component({ selector: 'app-list', template: 'The list' })
class List {}

@Component({ selector: 'app-refusal', template: 'No access' })
class Refusal {}

describe('sessionGuard', () => {
  const signIn = vi.fn();

  async function open(roles: Role[] | null): Promise<string | null | undefined> {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'list', component: List, canActivate: [sessionGuard('ADMIN', 'MANAGER')] },
          { path: 'forbidden', component: Refusal },
        ]),
        { provide: KeycloakPages, useValue: { signIn } },
      ],
    });
    TestBed.inject(Session).load().subscribe();
    TestBed.inject(HttpTestingController)
      .expectOne('/api/session')
      .flush({ user: roles && { roles } });
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/list?page=2');
    return harness.routeNativeElement?.textContent;
  }

  beforeEach(() => signIn.mockClear());

  it('opens the page to a person with one of the roles', async () => {
    expect(await open(['EMPLOYEE', 'MANAGER'])).toBe('The list');
  });

  it('says at the same address that a role is missing', async () => {
    expect(await open(['EMPLOYEE'])).toBe('No access');
    expect(TestBed.inject(Location).path()).not.toContain('forbidden');
    expect(signIn).not.toHaveBeenCalled();
  });

  it('sends a signed-out person to sign in and back to the page', async () => {
    expect(await open(null)).toBeUndefined();
    expect(signIn).toHaveBeenCalledWith('/list?page=2');
  });
});
