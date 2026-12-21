# Install and run

Follow these steps in order. Nothing here needs a human decision and nothing needs sudo.

## 0. Prerequisites (install these yourself, once)

| Requirement | Notes |
| --- | --- |
| JDK 21 | `java -version` must report 21.x. The build targets Java 21. |
| Network access for the first build | Gradle distribution + Maven Central dependencies. |
| ~1 GB free disk | Gradle caches, the runnable jar (~35 MB) and the H2 file database. |

No database, cache, queue or mail service is needed: H2 runs embedded and writes to `./data`.

## 1. Install (dependencies → build → schema → seed)

```bash
sh install.sh
```

This does exactly four things and then **exits**:

1. resolves Gradle and the Micronaut dependency tree (`sh ./gradlew shadowJar`);
2. produces `build/libs/ukulele-orchestra-songbook-all.jar`;
3. creates `./data` and lets Hibernate create the H2 schema;
4. runs the idempotent seeder (`sh seed.sh`) which creates the two demo members, eight songs and
   two gig setlists.

The seeder is safe to re-run — it checks before inserting, so restarting never duplicates data.

## 2. Seed as its own step (optional, already run by install)

```bash
sh seed.sh                      # idempotent: demo members + songbook, then exits
```

## 3. Run

```bash
sh start.sh                     # or: java -jar build/libs/ukulele-orchestra-songbook-all.jar
```

The server binds `0.0.0.0` and reads the port from `$PORT` (default `8080`).
Open <http://localhost:8080> — signed out, the app sends you to `/login`.

## 4. Sign in

| Email | Role | Password |
| --- | --- | --- |
| cenius@cenius.ai | Preview member (owns the full seeded songbook) | cenius |
| demo@ukulele.club | Club demo member (same seeded songbook) | strumalong |

The sign-in card shows both and can fill them for you with one click.

## 5. Test

```bash
sh ./gradlew test
```

The suite (`src/test/java/club/ukulele/songbook/SongbookApiTest.java`) boots the application against
an in-memory H2 database and exercises the real HTTP API: session auth, ownership scoping (another
member's song or setlist is a 404), song validation, search, the tuning preference and the setlist
key-change contract.

## Troubleshooting

| Symptom | Fix |
| --- | --- |
| `no built jar found` from `seed.sh`/`start.sh` | Run `sh install.sh` first (or just `sh start.sh`, which builds on demand). |
| Port already in use | `PORT=9090 sh start.sh` |
| Want a clean songbook | Stop the server and delete `./data`, then `sh seed.sh`. |
| Gradle cannot download | The first build needs network access; after that Gradle caches everything. |
