# Development Setup

## Prerequisites

- Docker or Podman, with Compose
- JDK 25
- Node.js 26 and pnpm, at the version `packageManager` names in `fastprod-frontend/package.json`
- A classic GitHub token with `read:packages`, for the private component library;
  `npm login --scope=@vertyll --registry=https://npm.pkg.github.com` keeps it in `~/.npmrc`

## Start the infrastructure

```bash
docker compose -f docker-compose.local.yml up -d
```

Every `docker compose` command here works verbatim as `podman compose`.

| Service    | Address                                     | Purpose                                         |
|------------|---------------------------------------------|-------------------------------------------------|
| PostgreSQL | `localhost:5432` (`postgres` / `postgres`)  | the `fastprod` database                         |
| Redis      | `localhost:6379`                            | the sessions                                    |
| Keycloak   | `http://localhost:9000` (`admin` / `admin`) | realm `fastprod`, imported on start             |
| MailDev    | `http://localhost:1080`                     | catches Keycloak's verification and reset mails |

The back-end's tests start the same PostgreSQL and Redis with Testcontainers: `TestcontainersConfiguration` names the
images at the tags this file and the cluster run, so a version change updates all three.

Keycloak imports `keycloak/realm-export.json` on its first start, with two accounts:

| Account                | Password   | Roles           |
|------------------------|------------|-----------------|
| `admin@fastprod.local` | `fastprod` | `USER`, `ADMIN` |
| `user@fastprod.local`  | `fastprod` | `USER`          |

> [!NOTE]
>
> The realm lives in the `keycloak-data` volume afterwards, so a change to the export file only takes effect after
> `docker compose -f docker-compose.local.yml down -v`.

## Run the applications

Start the back-end, then the front-end; each README says how, and lists its checks and production settings:
[back-end](../fastprod-backend/README.md), [front-end](../fastprod-frontend/README.md). The `.run` directory holds
IntelliJ run configurations for both.

| Application | Address                                 |
|-------------|-----------------------------------------|
| Front-end   | `http://localhost:4200`                 |
| Back-end    | `http://localhost:8080/swagger-ui.html` |

## Documentation checks

The Markdown is formatted and linted with [markright](https://github.com/vertyll/markright), at the version the
[Docs workflow](../.github/workflows/docs.yml) pins. Install that version, from an archive of its
[release](https://github.com/vertyll/markright/releases) or with `cargo install --locked markright@VERSION`, then run:

```bash
markright fmt
markright check
```

`fmt` rewrites what it can; `check` reports the rest and fails on any issue, as the workflow does on every push and
pull request, and `check --fix` does both in one run. [`.markright.toml`](../.markright.toml) chooses the formatters
and linters and what each one skips.
