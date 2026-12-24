# Authentication

The application never handles a credential. Keycloak (realm `fastprod`) owns every page that touches one: sign-up,
sign-in, email verification, password reset, two-factor authentication and acceptance of the terms of use. The
back-end is a BFF: it signs the user in, keeps the tokens in its session and gives the browser only a session cookie.

## Signing in

```mermaid
sequenceDiagram
    participant B as Browser
    participant N as nginx
    participant A as Back-end
    participant K as Keycloak
    participant R as Redis

    B->>N: GET /oauth2/authorization/keycloak
    N->>A: forwarded
    A-->>B: 302 to Keycloak, with state and the PKCE challenge
    B->>K: sign in on Keycloak's page
    K-->>B: 302 to /login/oauth2/code/keycloak on the front-end's address
    B->>N: GET /login/oauth2/code/keycloak?code&state
    N->>A: forwarded
    A->>K: code + client secret + PKCE verifier
    K-->>A: access, refresh and ID token
    A->>R: store the tokens in the session
    A-->>B: 302 to /, __Host-FASTPROD_SESSION and __Host-XSRF-TOKEN cookies
    B->>N: /api/... + cookies
    N->>A: forwarded
    Note over A: the request is authorized by the session's access token
```

1. The front-end sends the browser to `/oauth2/authorization/keycloak`, which nginx forwards to the back-end.
   `LocalizedAuthorizationRequestResolver` builds the authorization request with PKCE, passes the language from the
   `lang` cookie, and adds `prompt=create` for the sign-up button.
2. Keycloak returns to `/login/oauth2/code/keycloak` on the front-end's address. Spring Security exchanges the
   code, using the confidential client `fastprod-frontend` and its secret, and keeps the tokens in the HTTP session.
3. The browser lands on the page the sign-in was started from, named by the front-end in `return_to` and kept as Spring
   Security's saved request by `ReturnPage` (a path on this site only), or on `/`. A sign-in that fails lands on
   `/?login=failed`. A page that needs a session, and an API call whose session has ended, send the reader to sign in
   with the page they are on.
4. The front-end asks `GET /api/session` who is signed in. The answer creates or updates the person's copy in the
   database ([Accounts and employees](../fastprod-backend/docs/mechanisms/accounts-and-employees.md)) and carries the
   roles `ADMIN`, `MANAGER`, `EMPLOYEE` and `USER` as Keycloak grants them; for a visitor it names nobody.

The browser holds only the `__Host-FASTPROD_SESSION` cookie (`HttpOnly`, `SameSite=Lax`, `Secure`, `Path=/`, no
`Domain`) and the `__Host-XSRF-TOKEN` cookie (the same, but readable by scripts). The local profile runs on plain HTTP,
so there the cookies are `FASTPROD_SESSION` and `XSRF-TOKEN` and neither is `Secure`, as the `__Host-` prefix requires
`Secure`.

## Account actions

The profile page changes the password and turns the second factor on and off on Keycloak's own pages, so no password
and no TOTP secret passes through the application. `GET /api/users/me/second-factor` reads the caller's OTP
credential from Keycloak's account API (`/realms/fastprod/account/credentials`) with the caller's own access token,
which carries the `account` audience and the `manage-account` role every account gets, so the application needs no
right to read anyone else's credentials. The page then sends the signed-in browser to
`/oauth2/authorization/keycloak?kc_action=…`, and `LocalizedAuthorizationRequestResolver` passes `kc_action` on
to Keycloak when `KeycloakAccounts` finds it is `UPDATE_PASSWORD`, `CONFIGURE_TOTP` or `delete_credential:<id>` with a
UUID, and drops any other value. Keycloak shows only that page, asks to confirm a removal and removes a credential only
when it is the person's own, then returns through the usual sign-in.

## Every API request is authorized by a token

For a request with a session, `SessionAccessTokenFilter` takes the access token from the session, refreshing it when it
is about to expire, and authorizes the request with that token rather than with the session. The token is verified like
any resource server's: the signature against Keycloak's published keys, the issuer, the expiry and the audience
(`fastprod-api`). The request's identity and its roles (`realm_access.roles`) come from the token, not from the
session.

A client without a browser calls the same API with `Authorization: Bearer` and its own Keycloak token, and the same
checks apply. A token that is refused is answered `401` with `WWW-Authenticate: Bearer error="invalid_token"`, and one
that lacks the permission `403` with `WWW-Authenticate: Bearer error="insufficient_scope"` ([Error
responses](mechanisms/error-responses.md)).

Keycloak, for its keys and its tokens as for its account and Admin APIs, is called with the timeouts of
`spring.http.clients`: five seconds to connect and thirty to answer.

## Sessions and refreshing

The session lives in Redis for ten hours, and its access token is refreshed once per refresh token, across instances:
[Token refresh](../fastprod-backend/docs/mechanisms/token-refresh.md).

## Signing out

The front-end posts to `/api/auth/logout`. The back-end ends its session and answers with Keycloak's end-session
address, carrying the ID token; the browser follows it, Keycloak ends its session and returns to the front-end.

## CSRF

Every unsafe request repeats the CSRF cookie in a header: [CSRF](mechanisms/csrf.md).

## The sign-in pages

Keycloak draws the sign-in, sign-up, password reset and second-factor pages, and the mails it sends, with the theme in
[`keycloak/themes/fastprod`](../keycloak/themes/fastprod), so they look like the front-end, with its mark:

| Part                      | Holds                                                                                             |
|---------------------------|---------------------------------------------------------------------------------------------------|
| `login/theme.properties`  | extends `keycloak.v2`, whose templates draw every page, and names the legal pages                 |
| `login/template.ftl`      | the page frame: a top bar with the logo and the menus, a footer with the legal pages              |
| `login/resources`         | `css/app.css`, the look on PatternFly; `js/theme.js` and `js/language.js`, the theme and language |
| `login/messages`          | the texts of the bar and the footer, in Polish and English                                        |
| `email/html/template.ftl` | the frame of every mail; its texts stay Keycloak's own                                            |

The theme menu offers System, Light and Dark, as the application's does. The theme the reader last chose, in the
application or in that menu, is kept in the cookie `ui_theme_fastprod`, which both write, under the domain Keycloak
shares with the application and for a year, and each reads whenever a page loads.

The language goes both ways. The sign-in page opens in the application's language, sent as `ui_locales`; Keycloak shows
a signed-in person their account's language instead, so the application stores a signed-in person's choice there at
once, through `PUT /api/users/me/language`, and again before an account action. The language the reader last chose,
in the application or in Keycloak's own menu, is kept in the cookie `ui_locale_fastprod`, which both write, under the
domain Keycloak shares with the application, the parent of Keycloak's host (on localhost, every port), and for a year:
the front-end, which also keeps the `lang` cookie the back-end reads in step with it, reads it whenever a page loads and
writes it when the reader picks a language, and `language.js` writes it on a choice in Keycloak's menu. Being a shared
record rather than a message, it keeps the two in step however the reader moves between them.

`template.ftl` is a copy of `keycloak.v2`'s own, changed only where it says `Changed from keycloak.v2`. Keycloak builds
its pages from that template, so after an upgrade of Keycloak the copy is compared with the new release's and brought up
to date. The Keycloak theme workflow does the comparison: `keycloak/check-template.sh` fails when the template in the
Keycloak image of `docker-compose.local.yml` is not the one the copy was made from, recorded as `parentTemplateSha256`
in `theme.properties`, which changes with the copy. The links of the bar and the footer lead to the client's base URL,
`baseUrl` in the realm.

The colors, sizes and shapes are those of the front-end's component library; Keycloak cannot load the library, so
`css/app.css` holds a copy of its tokens. A mail's colors are written as hex, since mail clients read neither CSS
variables nor `light-dark()`.

The realm names the theme in `loginTheme` and `emailTheme`. Locally, compose mounts the folder into Keycloak. A Keycloak
that serves several applications, each in its own realm, takes it as a JAR in `/opt/keycloak/providers`:
`keycloak/build-theme.sh` writes `keycloak/target/fastprod-keycloak-theme.jar`, and `keycloak/Dockerfile` builds an
image holding it in `/themes`, which the Keycloak theme workflow publishes on a `keycloak-theme-v*` tag.

## Code

The classes are in `fastprod-backend/modules/security`.

| Class                                                               | Role                                                            |
|---------------------------------------------------------------------|-----------------------------------------------------------------|
| `config/SecurityConfig`                                             | the filter chain, CSRF and the token checks                     |
| `config/KeycloakSignInConfig`                                       | the client registration                                         |
| `config/LocalizedAuthorizationRequestResolver`                      | PKCE, the language and sign-up                                  |
| `config/ReturnPage`, `config/SignInLanding`                         | the page a sign-in returns to                                   |
| `config/SessionAccessTokenFilter`, `config/SessionAccessTokens`     | a session's request authorized by its token                     |
| `config/SingleFlightRefreshTokenProvider`, `config/SharedRefreshes` | one refresh per refresh token                                   |
| `config/SessionStoreConfig`                                         | how a session is stored in Redis                                |
| `config/LogoutUrlResponder`                                         | Keycloak's end-session address                                  |
| `config/KeycloakLanguageFilter`                                     | the language stored on the account before an account action     |
| `keycloak/KeycloakAccounts`, `keycloak/KeycloakAccount`             | the account actions, the second factor and the language         |
| `fastprod-frontend/src/app/core/session`                            | who is signed in, the routes' guard and the way back to sign-in |
| `fastprod-frontend/src/app/core/keycloak`                           | the shared language and theme, and the account actions          |
