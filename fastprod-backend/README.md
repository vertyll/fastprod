# fastprod — back-end

A Spring Boot REST API over PostgreSQL and Redis. It signs the user in and keeps the session
([Authentication](../docs/authentication.md)), and answers errors as translation keys
([Errors and translations](../docs/architecture.md#errors-and-translations)).

## Layout

A Gradle multi-module build; `app` assembles the others into one Spring Boot application.

| Module        | Holds                                                                 |
|---------------|-----------------------------------------------------------------------|
| `app`         | the application class, configuration and Flyway migrations            |
| `security`    | sign-in, the session and its tokens, the resource server and auditing |
| `user`        | accounts and their roles, and the Keycloak Admin API client           |
| `employee`    | employee management, through `user`'s API                             |
| `translation` | the message catalog, its defaults and the admin overrides             |
| `file`        | profile pictures, stored on the local disk                            |
| `common`      | the base entity, error handling and shared DTOs                       |

A module reaches another only through that module's `api` package, such as `user.api.UserAccounts`, and the modules
depend on one another without cycles; `common` is the shared kernel every module may use. `ModuleBoundariesTest` in
`app` checks both on every build.

## Pictures

A profile picture is sent as it was chosen, with the square the person picked. `file` crops it, scales it to 512 pixels,
stores it as a new JPEG in the upload folder and serves it from `/pictures`; since a picture never changes under
its address, a browser keeps it. The one it replaces is deleted once the change is stored.

## API

The Swagger UI at `http://localhost:8080/swagger-ui.html` (local profile only) lists every endpoint. Access is
decided by `@PreAuthorize` on each controller method, on top of `SecurityConfig`, which admits the public paths and
requires a token for the rest.

- The paths stand at the root, without a version or an `/api` prefix; the front-end's nginx adds and
  removes the prefix.
- Fields and parameters are in `snake_case`, which Jackson makes of the names in the code
  (`spring.jackson.property-naming-strategy`), and the constants of an enumeration in `UPPER_SNAKE_CASE`.
- A field the API does not know is refused with `400` rather than passed over
  (`spring.jackson.deserialization.fail-on-unknown-properties`), so a misspelled name is found at once.
- `OperationDescriptions` adds to the OpenAPI description of every endpoint the roles it asks for, taken from
  `@PreAuthorize`, and the problem document it refuses with. `uid` stands for anyone signed in, and
  `@SecurityRequirements` without a value asks for nothing. A refusal of the endpoint's own, such as `409`, is an
  `@ApiResponse` on its method; the ones anyone expects are its `default` response.
- The `Location` of what was created is named in the `headers` of its `@ApiResponse`, which points to the header
  `OperationDescriptions` describes. A field or a parameter called `language` is given the format `bcp47`.
- A role and a language may gain a value without the API being broken, so the description lists the values as
  `examples` after the words "Extensible enum.", not as a closed `enum`: a client has a default for one it does not
  know. `OpenEnumerations` does it, for the types `OpenApiModels` names.
- An identifier is a string in JSON, which `Identifier` in `common` makes of the number in the code; a path whose
  identifier is no number answers `404`.
- What `POST` creates is named in `Location` by its whole address, which begins with the public one
  of the configuration: neither the prefix the proxy removed nor the `Host` header decides it.
- A list that can grow comes by pages of `?limit=` entries, up to 100, with the
  whole addresses of the pages one can go to: `self`, `first`, `prev`, `next` and `last`. `prev` is left out on the
  first page and `next` on the last. `?q=` searches the list, and `?sort=-last_name,email` orders it, `-` for
  descending.
- `Prefer: return=total-count` (RFC 7240) asks how many entries the list has, and the page then has it in `total`
  and says `Preference-Applied: return=total-count`.
  Counting reads the whole list, so it is done only for who shows the number.
- A page starts from a cursor, the `?cursor=` in those addresses, rather than from a number of entries to skip, so
  nothing repeats and nothing is left out while others change the list. `CursorPage` in `common` reads the page, and
  `CursorSeal` encrypts the cursor with `CURSOR_KEY` and binds it to the path, the filters and the order: with others it
  answers `400`.

### The linter of the description

`ApiDescriptionTest` writes the description to `modules/app/build/openapi/openapi.json`, and CI lints it with Spectral
by the rules in `config/spectral/ruleset.yaml`, most of which follow the Zalando guidelines. By hand, after the tests:

```bash
npx --yes @stoplight/spectral-cli@6.17.1 lint modules/app/build/openapi/openapi.json --ruleset config/spectral/ruleset.yaml --fail-severity warn
```

## Database

PostgreSQL, migrated by Flyway (`modules/app/src/main/resources/db/migration`); Hibernate only validates the schema.

## Mechanisms

- [Token refresh](docs/mechanisms/token-refresh.md) – How the session keeps a valid access token without signing the
  user out when requests race.
- [Accounts and employees](docs/mechanisms/accounts-and-employees.md) – How a person gets a local account, and how an
  administrator creates an employee.
- [Translation catalog](docs/mechanisms/translation-catalog.md) – Where the text behind every message key comes from,
  and how an administrator's edits survive a deployment.

## Running it

Start the infrastructure first ([Development Setup](../docs/development-setup.md)), then:

```bash
./gradlew :modules:app:bootRun
```

The `local` profile is the default and points at the local containers; it listens on `http://localhost:8080`.

## Checks

```bash
./gradlew spotlessApply   # format
./gradlew check -x test   # Spotless and static analysis
./gradlew test
```

## Production

The image runs with the `prod` profile, which takes its settings from the environment:

| Variable                                                                | Purpose                                                                               |
|-------------------------------------------------------------------------|---------------------------------------------------------------------------------------|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`                                  | PostgreSQL                                                                            |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`                            | Redis, which holds the sessions, reached over TLS                                     |
| `INTERNAL_CA_CERT`                                                      | the certificate Redis's own is verified against, `file:` before a path                |
| `KEYCLOAK_REALM_URL`                                                    | the realm at its public address                                                       |
| `KEYCLOAK_BACKCHANNEL_REALM_URL`                                        | the same realm at Keycloak's in-cluster address                                       |
| `KEYCLOAK_CLIENT_SECRET`                                                | the `fastprod-frontend` client that signs users in                                    |
| `KEYCLOAK_ADMIN_CLIENT_SECRET`                                          | the `fastprod-backend` client that manages accounts                                   |
| `FRONTEND_URL`                                                          | the application's address, which signing out returns to and links in lists begin with |
| `CURSOR_KEY`                                                            | the AES key that seals cursors: `openssl rand -base64 32`                             |
| `FILE_UPLOAD_PATH`                                                      | where pictures are written                                                            |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | SMTP                                                                                  |
