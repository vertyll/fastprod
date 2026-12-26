# Architecture

## Two applications

```mermaid
flowchart LR
    browser([Browser])
    front["fastprod-frontend<br/>nginx, Angular"]
    back["fastprod-backend<br/>Spring Boot"]
    kc[Keycloak]
    redis[("Redis<br/>sessions")]
    db[(PostgreSQL)]
    files[("Upload directory<br/>profile pictures")]

    browser -- "__Host-FASTPROD_SESSION cookie" --> front
    front -- "/api, /oauth2, /pictures forwarded" --> back
    back -- "sign-in, refresh, token keys, Admin API for employees" --> kc
    back --> redis
    back --> db
    back --> files
```

| Application                                           | What it is                                                                |
|-------------------------------------------------------|---------------------------------------------------------------------------|
| [`fastprod-frontend`](../fastprod-frontend/README.md) | an Angular application, and nginx, which serves it and passes the API on  |
| [`fastprod-backend`](../fastprod-backend/README.md)   | a Spring Boot API over PostgreSQL and Redis, which also signs the user in |

The browser talks only to the front-end's nginx, which forwards `/api/*`, `/oauth2/*`, `/login/oauth2/*` and
`/pictures/*` to the back-end; `/api` ends at nginx, so `/api/employees` reaches the back-end as `/employees`. The
back-end's cookies are therefore set on the front-end's address and every API call is same-origin.

Both check access: a route of the front-end asks for a role before it opens (`sessionGuard`), and the back-end refuses
the call, so hiding a button is never the only guard.

## Errors and translations

The back-end answers every refusal with a message key, and the front-end renders it from the back-end's catalog: [Error
responses](mechanisms/error-responses.md).
