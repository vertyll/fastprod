import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { map, Observable, tap } from 'rxjs';
import { API } from '../api';
import { KeycloakPages } from '../keycloak';
import { Person } from '../person';
import { Role } from './role';

/** Who is signed in. The session itself is the back end's; the browser holds only its cookie. */
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly http = inject(HttpClient);
  private readonly pages = inject(KeycloakPages);
  private readonly state = signal<Person | null>(null);

  readonly me = this.state.asReadonly();
  readonly signedIn = computed(() => this.state() !== null);

  load(): Observable<Person | null> {
    return this.http.get<{ user: Person | null }>(`${API}/session`).pipe(
      map(({ user }) => user),
      tap(user => this.state.set(user)),
    );
  }

  /** Whether the person holds one of these roles. The back end checks it as well; here it decides what is offered. */
  hasAnyRole(...roles: Role[]): boolean {
    return this.state()?.roles.some(role => roles.includes(role)) ?? false;
  }

  signOut(): Observable<void> {
    return this.http
      .post<{ logout_url: string }>(`${API}/auth/logout`, {})
      .pipe(map(({ logout_url }) => this.pages.leaveFor(logout_url)));
  }
}
