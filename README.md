# Matchday Streaming Football

Matchday is a self-hosted service that collates online football videos and serves them as
[HLS](https://developer.apple.com/streaming/) streams via a RESTful API. It scans configured websites for
matches, organizes them by competition and team, and uses FFmpeg to convert the videos into streams on demand.

Built with Java 19 and Spring Boot 4. This repository contains the back-end only.

> **Disclaimer:** Matchday is intended for educational purposes only and may not be used to violate copyright law.

## Contents

- [Features](#features)
- [How it works](#how-it-works)
- [Requirements](#requirements)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [API](#api)
- [Plugins](#plugins)
- [Administration](#administration)
- [Security](#security)
- [Development](#development)
- [License](#license)

## Features

- **Event aggregation** from configured websites, using customizable regular expressions
- **On-demand HLS streaming**, with automatic selection of a preferred video source
- **Live status updates** for video streams and the VPN over WebSockets
- **Artwork management** for teams and competitions, plus generated match artwork
- **Scheduled tasks** to refresh events, prune old videos and check the VPN
- **User authentication**, with a separate administrator role
- **Backup and restore**, JSON export/import, and consistency checks with auto-healing
- **Optional integrations** with OpenVPN and [FlareSolverr](https://github.com/FlareSolverr/FlareSolverr)

## How it works

1. A **data source** describes a website and the patterns used to extract matches from it.
2. A **data source plugin** scans the site and saves the matches it finds, including links to their video files.
3. When a stream is requested, a **file server plugin** resolves each link to a direct download URL.
4. **FFmpeg** converts the video to an HLS playlist and segments, which are stored on disk.
5. Clients play the stream from the API. Expired video data is pruned on a schedule.

## Requirements

Linux is the intended platform: VPN support relies on Unix paths such as `/etc/openvpn`.

| Dependency         | Notes                                         |
|--------------------|-----------------------------------------------|
| JDK 19             | Gradle toolchain version                      |
| MySQL 8            | Primary database                              |
| FFmpeg and FFprobe | Locations set by environment variables        |
| `mysqldump`        | Must be on the `PATH`                         |
| `telnet`           | Must be on the `PATH` and support `--version` |
| OpenVPN            | Optional                                      |
| FlareSolverr       | Optional, but `FLARE_URL` must still be set   |

FFmpeg, FFprobe, `mysqldump` and `telnet` are checked at startup; the application will not start if any
of them cannot be run.

## Getting started

### 1. Get the code

```shell
git clone https://github.com/tomasagray/matchday.git
cd matchday
```

### 2. Create a database

```sql
CREATE
    DATABASE matchday;
CREATE
    USER 'matchday'@'localhost' IDENTIFIED BY 'change-me';
GRANT ALL PRIVILEGES ON matchday.* TO
    'matchday'@'localhost';
```

Flyway creates the schema on first launch. Adjust the user's host if MySQL runs on another machine.

### 3. Create the administrator password

On first launch, Matchday creates a user named `admin` with a password read from a file. The password must be at least
14 characters long.

```shell
mkdir -p ~/.matchday
(umask 077 && openssl rand -base64 24 > ~/.matchday/admin_pass.txt)
```

The file is only used to create the user; changing it later does not change the password.

### 4. Set the environment

Create the following environment file:

```shell
DB_URL=jdbc:mysql://localhost:3306/matchday
DB_USER=matchday
DB_PASSWORD=change-me
DATA_ROOT=/var/lib/matchday
CONFIG_ROOT=/etc/matchday
FFMPEG=/usr/bin/ffmpeg
FFPROBE=/usr/bin/ffprobe
FLARE_URL=http://localhost:8191/v1
ADMIN_PASSWORD_LOCATION=~/.matchday/admin_pass.txt
REMEMBER_ME_KEY=replace-with-a-long-random-string
ALLOWED_ORIGINS=http://localhost:3000
```

The user running Matchday needs write access to `DATA_ROOT` and `CONFIG_ROOT`. Missing directories are created.

### 5. Build and run

```shell
./gradlew bootJar
java -Dspring.profiles.active=production -jar build/libs/matchday-0.4.8.jar
```

Always set a [profile](#profiles).

### 6. Check that it is running

```shell
curl http://localhost:8080/api/v1/info
```

This endpoint is public; most others require you to [log in](#authentication).

To refresh all data sources at launch, append `--startup-refresh` to the `java` command. At least one
[data source](#adding-a-data-source) must already be configured.

## Configuration

### Environment variables

| Variable                  | Description                                                      |
|---------------------------|------------------------------------------------------------------|
| `DB_URL`                  | JDBC URL, including host, port and database name                 |
| `DB_USER`                 | Database user                                                    |
| `DB_PASSWORD`             | Database password                                                |
| `DATA_ROOT`               | Root directory for artwork, videos, backups and logs             |
| `CONFIG_ROOT`             | Directory for `settings.json`                                    |
| `FFMPEG`                  | Path to the `ffmpeg` executable                                  |
| `FFPROBE`                 | Path to the `ffprobe` executable                                 |
| `FLARE_URL`               | FlareSolverr endpoint, e.g. `http://localhost:8191/v1`           |
| `ADMIN_PASSWORD_LOCATION` | File containing the initial `admin` password                     |
| `REMEMBER_ME_KEY`         | Secret key for "remember me" logins                              |
| `ALLOWED_ORIGINS`         | Comma-separated front-end origins allowed to call the API (CORS) |

### Profiles

| Profile          | Description                                                        |
|------------------|--------------------------------------------------------------------|
| `production`     | MySQL and user logins; logs to `DATA_ROOT/log/matchday.log`        |
| `dev-persistent` | MySQL and user logins, for development                             |
| `dev-volatile`   | H2 database and console, `TRACE` logging, no Matchday login system |
| `test-volatile`  | Used by the tests; in-memory H2 with Flyway disabled               |

### Runtime settings

Administrators can read these at `GET /admin/settings` and change them at `PATCH /admin/settings` without a restart.
They are saved to
`CONFIG_ROOT/settings.json`, and the previous version is kept in `settings.backup.json`.

**Once `settings.json` exists, its values override the defaults**, including those derived from `DATA_ROOT` and
`FLARE_URL`.

| Setting path                                | Default                      | Description                            |
|---------------------------------------------|------------------------------|----------------------------------------|
| `/filesystem/artwork/storage_location`      | `DATA_ROOT/artwork`          | Artwork directory                      |
| `/filesystem/video_location`                | `DATA_ROOT/videos`           | Video directory                        |
| `/filesystem/backup_location`               | `DATA_ROOT/backup`           | Backup directory                       |
| `/filesystem/log_location`                  | `DATA_ROOT/log/matchday.log` | Log file                               |
| `/tasks/refresh_datasources`                | `0 0 1 * * ?`                | Event refresh schedule (daily, 01:00)  |
| `/tasks/prune_videos`                       | `0 0 3 * * ?`                | Video pruning schedule (daily, 03:00)  |
| `/tasks/video_expire_days`                  | `14`                         | Age at which videos are pruned         |
| `/tasks/vpn_heartbeat`                      | `0 0 */6 * * ?`              | VPN check schedule (every 6 hours)     |
| `/vpn/autostart/enabled`                    | `false`                      | Connect to the VPN at startup          |
| `/system/network/address/unprotected`       | *(empty)*                    | Your public IP address without the VPN |
| `/system/services/flaresolverr/url`         | `FLARE_URL`                  | FlareSolverr endpoint                  |
| `/system/services/flaresolverr/max-timeout` | `30000`                      | FlareSolverr timeout (ms)              |
| `/plugin/ffmpeg/ffmpeg/additional-args`     | See `ffmpeg.properties`      | Extra FFmpeg arguments, in pairs       |

Enabled plugins and the base FFmpeg/FFprobe arguments are stored the same way.

Other defaults live in [`src/main/resources`](src/main/resources). For example, `video.properties` sets the number
of simultaneous streams (`1`). As with any Spring Boot property, they can be overridden at launch.

## API

All paths are relative to `http://<host>:8080/api/v1`. Responses are mostly JSON with HATEOAS links; start at the
root (`/`) to discover the main collections. Event, match and team lists accept `page` (from 0) and `size`.

### Authentication

Matchday uses session cookies. Everything except `/csrf-token`, `/info` and `/login` requires a login, and paths
under `/admin` also require the administrator role.

`POST`, `PUT`, `PATCH` and `DELETE` requests, including the login itself, need a CSRF token. Get one from
`GET /csrf-token` and send it in the `X-XSRF-TOKEN` header, along with your cookies:

```shell
API=http://localhost:8080/api/v1
token() { curl -s -b cookies.txt -c cookies.txt "$API/csrf-token" | jq -r .token; }

# Log in
curl -i -b cookies.txt -c cookies.txt -H "X-XSRF-TOKEN: $(token)" \
     --data-urlencode "username=admin" \
     --data-urlencode "password=$(cat ~/.matchday/admin_pass.txt)" \
     "$API/login"

# Scan all data sources
curl -b cookies.txt -c cookies.txt -H "X-XSRF-TOKEN: $(token)" \
     -H "Content-Type: application/json" -d '{}' \
     "$API/admin/data-sources/refresh"
```

A successful login returns `204`; a failed one returns `401`. Get a new CSRF token after logging in. Add
`remember=true` to the login form to stay logged in for 30 days. `GET /user/me` returns the current user.

### Main endpoints

| Method   | Path                                                 | Description                      |
|----------|------------------------------------------------------|----------------------------------|
| `GET`    | `/info`                                              | Application information          |
| `GET`    | `/events`                                            | All events                       |
| `GET`    | `/matches`, `/matches/match/{id}`                    | List or fetch matches            |
| `POST`   | `/matches/match`                                     | Add a match                      |
| `PATCH`  | `/matches/match`                                     | Update a match                   |
| `DELETE` | `/matches/match/{id}`                                | Delete a match                   |
| `GET`    | `/matches/match/{id}/artwork`                        | Match artwork image              |
| `GET`    | `/highlights/highlight-shows`                        | Highlight shows                  |
| `GET`    | `/competitions`, `/competitions/competition/{id}`    | List or fetch competitions       |
| `GET`    | `/competitions/competition/{id}/events`, `.../teams` | A competition's events or teams  |
| `GET`    | `/teams`, `/teams/team/{id}`                         | List or fetch teams              |
| `GET`    | `/teams/team/{id}/matches`, `.../competitions`       | A team's matches or competitions |
| `GET`    | `/countries`                                         | Countries                        |

Teams and competitions are added, updated and deleted in the same way as matches. Their artwork is managed under
`.../artwork/{role}`, where the role is `emblem`, `fanart` or `poster`.

### Streaming

| Method   | Path                                               | Description                                    |
|----------|----------------------------------------------------|------------------------------------------------|
| `GET`    | `/video/event/{eventId}/video-sources`             | Available video sources                        |
| `GET`    | `/video/event/{eventId}/playlist/preferred`        | **Start** or resume the preferred stream       |
| `GET`    | `/video/stream/{fileSrcId}/playlist`               | **Start** or resume a specific source          |
| `GET`    | `/video/part/{partId}/playlist.m3u8`               | HLS playlist for one part, e.g. the first half |
| `POST`   | `/video/stream/{fileSrcId}/{videoFileId}/download` | Download a single part                         |
| `POST`   | `/video/stream/{fileSrcId}/kill-streams`           | Stop all streams for a source                  |
| `DELETE` | `/video/stream/{fileSrcId}/streams`                | Delete a source's video data                   |
| `DELETE` | `/video/stream/{fileSrcId}`                        | Delete the video source itself                 |

To watch a match, request one of its playlists, then open the returned part links in an HLS-capable player. The
player must send your session cookie. The `kill-streams` and `streams` endpoints require a
`Content-Type: application/json` header.

### Administration endpoints

| Method         | Path                                                | Description                   |
|----------------|-----------------------------------------------------|-------------------------------|
| `GET`          | `/admin/data-sources`                               | Data sources                  |
| `POST`         | `/admin/data-sources/refresh`                       | Scan all enabled data sources |
| `POST`         | `/admin/data-sources/refresh/on-url`                | Scan a single page            |
| `GET`          | `/admin/data-source-plugins`, `/admin/file-servers` | Installed plugins             |
| `POST`         | `/admin/file-servers/users/login`                   | Log in to a file server       |
| `GET`, `PATCH` | `/admin/settings`                                   | Read or update settings       |
| `GET`, `PATCH` | `/admin/logging/level`                              | Read or update the log level  |

Backup, sanity check and VPN endpoints are described under [Administration](#administration). See the
[controllers](src/main/java/net/tomasbot/matchday/api/controller) for the full API.

### WebSockets

Status updates use STOMP over SockJS. Connect to `/api/v1/ws/stomp`, then use these destinations:

| Status        | Subscribe                              | Request an update                   |
|---------------|----------------------------------------|-------------------------------------|
| Video streams | `/ws/subscription/video-stream-status` | `/ws/subscribe/video-stream-status` |
| VPN           | `/ws/subscription/admin/vpn-status`    | `/ws/subscribe/admin/vpn-status`    |

Send a video file ID to the video stream destination to request its current state.

## Plugins

| Plugin          | Type        | Description                                  |
|-----------------|-------------|----------------------------------------------|
| FileFox         | File server | Resolves FileFox download links              |
| FileJoker       | File server | Resolves FileJoker download links            |
| FFmpeg          | I/O         | Reads video metadata and creates HLS streams |
| Disk Manager    | I/O         | Manages local storage                        |
| Artwork Creator | Artwork     | Generates match artwork from a template      |

Data source plugins scan websites for events; `GET /admin/data-source-plugins` lists the ones installed.

Data source and file server plugins can be enabled or disabled through the API. File servers generally require an
account; log in with a username and password, or upload cookies to
`/admin/file-servers/users/user/login-with-cookies`.

### Adding a data source

Submit data sources to `POST /admin/data-sources/data-source`. Each one has:

- `title`, `baseUri`, and the `pluginId` of a data source plugin (from `/admin/data-source-plugins`)
- `clazz`, the type of event to create, e.g. `net.tomasbot.matchday.model.Match`
- `patternKits`, each with a target `clazz`, a regular expression (`pattern`), and `fields` mapping its
  capture group numbers to field names
- `linkSelector`, an optional selector for links
- `enabled`, which must be `true` for the source to be scanned

`GET /admin/data-sources/pattern-kit-templates` lists the fields available for each type. If a site is protected by a
browser
challenge, route it through FlareSolverr:

```
POST /admin/data-sources/data-source/{id}/use-flaresolverr?enabled=true
```

The `application.connection-manager.user-agent` property must match your FlareSolverr instance's user agent.

### Writing a plugin

Implement [`DataSourcePlugin`](src/main/java/net/tomasbot/matchday/plugin/datasource/DataSourcePlugin.java) or
[`FileServerPlugin`](src/main/java/net/tomasbot/matchday/plugin/fileserver/FileServerPlugin.java) as a Spring
component with a unique, fixed plugin ID.

## Administration

### Backup and restore

| Method   | Path                                                   | Description               |
|----------|--------------------------------------------------------|---------------------------|
| `GET`    | `/admin/restore-points`                                | List restore points       |
| `POST`   | `/admin/restore-points/restore-point`                  | Create a restore point    |
| `POST`   | `/admin/restore-points/restore-point/{id}/restoration` | Restore the system        |
| `GET`    | `/admin/restore-points/restore-point/{id}/download`    | Download as a ZIP archive |
| `DELETE` | `/admin/restore-points/restore-point/{id}`             | Delete a restore point    |
| `POST`   | `/admin/system/dehydration`                            | Export data as JSON       |
| `POST`   | `/admin/system/rehydration`                            | Import exported JSON      |

Restore points contain the database, artwork and logs, but **not videos**. Restoring replaces the current data,
after first creating a new restore point.

Matchday does not pass credentials to `mysqldump`, so add them to the `~/.my.cnf` of the user running it:

```ini
[mysqldump]
user=matchday
password=change-me
```

### Sanity checks

A sanity report finds artwork and video records that do not match the files on disk. Restore points cannot be
created until these problems are resolved.

- `GET /admin/sanity-report/html` or `/admin/sanity-report/json`: create a report
- `POST /admin/sanity-report/auto-heal/{id}`: attempt to fix the reported problems

### VPN

1. Put `.ovpn` files in `/etc/openvpn/ovpn_udp`, named like `us1234.<...>.ovpn`.
2. Put your VPN credentials in `/etc/openvpn/auth.txt`.
3. Set `/system/network/address/unprotected` to your normal public IP address. Without it, the VPN status is always
   reported as an error.
4. Review `vpn.properties`; its default route assumes a `192.168.0.0/24` local network.

Control the connection with `POST /admin/vpn/start`, `/stop` and `/restart`. By default, a random server whose name
starts with `us` is used; choose one with `?server=us1234`. Matchday needs sufficient privileges to run `openvpn`.

The VPN is not a kill switch: Matchday does not block traffic when it is disconnected.

### Log levels

Change Matchday's log level at runtime by sending, for example, `{"level": "DEBUG"}` to
`PATCH /admin/logging/level`. `GET /admin/logging/supported-levels` lists the available levels. The change lasts
until the next restart.

## Security

- Run Matchday behind a reverse proxy with HTTPS if it is reachable from other machines; it serves plain HTTP by
  default, including logins.
- Use the `production` profile. `dev-volatile` allows remote access to the H2 console and does not use Matchday's
  login system.
- Keep `REMEMBER_ME_KEY` and the administrator password file private.
- Only the `admin` user is created automatically, and there is no API for adding users yet.
- User passwords are hashed with BCrypt, but file server credentials are **not encrypted** by the application.
  Protect the database, backups and JSON exports accordingly.

## Development

### Project layout

```
src/main/java/net/tomasbot/matchday/
├── api/        REST controllers, resources and services
├── common/     Shared utilities, including the FlareSolverr client
├── config/     Spring configuration and runtime settings
├── db/         Repositories and converters
├── log/        Logging aspects (AspectJ)
├── model/      Domain model
├── plugin/     Data source, file server, I/O and artwork plugins
└── startup/    Startup checks and initial data loading
```

Database migrations are in `src/main/resources/db/migration`.

### Running and testing

Shared IntelliJ IDEA run configurations are in [`.run`](.run): one for the application and four for the tests (all,
unit, integration and admin). Edit their environment variables, JDK and paths to match your machine.

The tests use the `test-volatile` profile. Some also need network access or external services.

To run the application from Gradle, set the [environment variables](#environment-variables) and a profile:

```shell
SPRING_PROFILES_ACTIVE=dev-persistent ./gradlew bootRun
```

### Releases

The version is set by `appVersion` in `gradle.properties`. Changes are recorded in the
[changelog](CHANGELOG.md), and the project follows [Semantic Versioning](https://semver.org/).

## License

Matchday is licensed under version 3.0 of the [GNU General Public License](LICENSE.txt).

> *NOTE: This document was created using Artificial Intelligence*