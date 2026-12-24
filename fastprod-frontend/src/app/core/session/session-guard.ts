import { inject } from '@angular/core';
import { CanActivateFn, RedirectCommand, Router } from '@angular/router';
import { KeycloakPages } from '../keycloak';
import { Role } from './role';
import { Session } from './session';

/**
 * A page for signed-in people, or only for those with one of the roles. A signed-out person is sent to sign in, and
 * back to that page after; one without the role is told so at the same address.
 */
export function sessionGuard(...roles: Role[]): CanActivateFn {
  return (_route, state) => {
    const session = inject(Session);
    if (!session.signedIn()) {
      inject(KeycloakPages).signIn(state.url);
      return false;
    }
    if (roles.length === 0 || session.hasAnyRole(...roles)) {
      return true;
    }
    return new RedirectCommand(inject(Router).parseUrl('/forbidden'), { skipLocationChange: true });
  };
}
