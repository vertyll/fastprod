# fastprod — front-end

An Angular application, served by nginx. It holds no token: sign-in and the session belong to the back-end
([Authentication](../docs/authentication.md)).

## Layout

| Path                    | Holds                                                                                             |
|-------------------------|---------------------------------------------------------------------------------------------------|
| `src/app/home`          | the start page: a visitor's way to sign in, and the dashboard                                     |
| `src/app/employees`     | the list of employees, one employee, and the page to add or change one                            |
| `src/app/translations`  | the texts of the catalog and the form to change one                                               |
| `src/app/profile`       | the signed-in person's data and picture, and their password and second factor                     |
| `src/app/legal`         | the terms of use and the privacy policy                                                           |
| `src/app/layout`        | the top bar, the side bar, the bottom bar of a phone, and the navigation they show                |
| `src/app/shared`        | what more than one page uses: the pages of a list, the search, pictures and roles                 |
| `src/app/core`          | the session, the texts, the errors and the page's title                                           |
| `src/app/core/keycloak` | Keycloak's pages: the shared language and theme, the account actions; only `index.ts` is imported |
| `nginx`                 | the server of the image: the application, its security headers and the way to the back-end        |

The components, the colors and the light and dark themes are those of Vertyll UI, with its default theme.

## Access

A route names the roles it is for in `sessionGuard`, in `app.routes.ts`: a visitor is sent to sign in and comes back to
the page, and a person without the role sees that they may not open it. The navigation shows only the places a person
may go. Neither replaces the back-end's own check of every call.

## Navigation

`src/app/layout/navigation.ts` holds the whole navigation as data: the modules, the places in each, what can be begun
there, and the roles each is for. The layout draws the library's parts from it, so a new place is one more entry there.
The modules stand in the top bar and the open module's places in the side bar; on a phone both stand at the bottom, one
over the other.

## Lists

The back-end searches, filters, sorts and pages every list. The choice is kept in the address, so a page can be
reloaded, shared and gone back to. A list loads anew when it is pulled down from its top, by a finger or a wheel, and by
the button beside its heading.

## Text

Every label and every error is a key of the back-end's catalog ([Errors and
translations](../docs/architecture.md#errors-and-translations)), which ngx-translate loads and `IcuMessageCompiler`
formats: `'key' | translate: args` for a label, `ErrorMessages.show(error)` for a failed call, and
`fieldErrorsOf(error)` next to a form's input. The language is kept in the `lang` cookie, which the back-end also passes
to Keycloak.

Texts are fetched when the application starts and when the language changes. A key without a text in the language shown
is shown as the key, and `ReportingMissingTranslationHandler` logs it as a warning in the console, once; an
administrator fills it in ([Translation catalog](../fastprod-backend/docs/mechanisms/translation-catalog.md)).

The language is `pl` or `en`. Dates, times and numbers are written by the browser's `Intl`, which needs the country too,
so `LanguageChoice.locale` gives it `pl-PL` or `en-US`; the names of days and months and the first day of the week come
from there, not from the catalog.

The components of Vertyll UI have no words of their own. A text that is the same wherever a component stands, such as
the name of the button that closes a dialog, is given once for each kind of component, with the `provideUi…Texts`
functions in `src/app/core/ui-texts.ts`, from the catalog and as a signal, so it follows the language. A single
component may still be given its own through its input.

## Running it

Start the infrastructure and the back-end first ([Development Setup](../docs/development-setup.md)), then:

```bash
pnpm install
pnpm start
```

The application is at `http://localhost:4200`. `proxy.conf.json` passes the API on to `http://localhost:8080`.

## Checks

```bash
pnpm run format
pnpm run lint
pnpm run test
```

## Production

The image listens on 8080 and needs `BACKEND_INTERNAL_URL`, the address nginx reaches the back-end at; without it the
container does not start. Building it takes a build secret `npmrc` that lets pnpm read the component library:

```bash
docker build --secret id=npmrc,src=$HOME/.npmrc -t fastprod-frontend .
```

## Security headers

[`nginx/security-headers.conf`](nginx/security-headers.conf) holds the headers of every page. The policy in
`Content-Security-Policy` carries a nonce, new for every request, which nginx also writes into `index.html` for Angular
to put on the scripts and style elements it adds. With `'strict-dynamic'` only those scripts and the chunks they load
run, and no other inline script, style element or style attribute applies.
