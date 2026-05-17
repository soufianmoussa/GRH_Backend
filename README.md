# sirhBackend

## Backend Docker environment

This compose stack runs only the backend dependencies and API:

- PostgreSQL on the `postgres` service name
- MinIO on the `minio` service name
- Spring Boot backend on the `docker` profile

Local development remains unchanged. The default `application.properties` still supports local values such as `localhost`; Docker uses `src/main/resources/application-docker.properties`.

### Configure environment

Create a local `.env` file from the example and replace the placeholder secrets:

```bash
cp .env.example .env
```

Important Docker values:

```properties
POSTGRES_DB=sirhv2
POSTGRES_USER=postgres
POSTGRES_PASSWORD=change_me_strong_password
BACKEND_PORT=8080
POSTGRES_PORT=5432
MINIO_PORT=9000
MINIO_CONSOLE_PORT=9001
MINIO_ACCESS_KEY=change_me_access_key
MINIO_SECRET_KEY=change_me_secret_key
```

Generate `JWT_SECRET` before running the stack, then add it to your real `.env` file:

```bash
openssl rand -hex 32
```

The backend container receives:

```properties
SPRING_PROFILES_ACTIVE=docker
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/${POSTGRES_DB}
MINIO_ENDPOINT=http://minio:9000
```

Do not use `localhost` for PostgreSQL or MinIO from inside Docker containers. Use the compose service names: `postgres` and `minio`.

### Run

Build and start the backend stack:

```bash
docker compose up --build
```

Run in the background:

```bash
docker compose up --build -d
```

Follow backend logs:

```bash
docker compose logs -f backend
```

Stop containers and keep volumes:

```bash
docker compose down
```

Stop containers and delete PostgreSQL/MinIO data volumes:

```bash
docker compose down -v
```

### Flyway and schema management

Flyway runs automatically when the backend starts. Existing migrations in `src/main/resources/db/migration` are not modified by Docker.

The Docker Spring profile uses:

```properties
spring.flyway.enabled=true
spring.jpa.hibernate.ddl-auto=validate
```

Do not use `ddl-auto=update` for the Docker profile. Schema changes should be added through new Flyway migrations.

### Common errors

`Connection to localhost:5432 refused` from the backend:
The backend is using a local datasource URL. Make sure `SPRING_PROFILES_ACTIVE=docker` is set and the Docker datasource URL points to `jdbc:postgresql://postgres:5432/...`.

`MinIO connection refused` from the backend:
Use `MINIO_ENDPOINT=http://minio:9000` for Docker. `http://localhost:9000` is only for tools running on the host.

`postgres` or `minio` stays unhealthy:
Check service logs with `docker compose logs postgres` or `docker compose logs minio`. Verify credentials in `.env`; if credentials changed after the first run, recreate volumes with `docker compose down -v`.

`Validate failed: Migration checksum mismatch`:
An already-applied Flyway migration was edited. Restore the original migration content or repair the database intentionally after coordinating with the team.

`Port is already allocated`:
Change `BACKEND_PORT`, `POSTGRES_PORT`, `MINIO_PORT`, or `MINIO_CONSOLE_PORT` in `.env`, then run `docker compose up --build` again.

## GitHub Actions pipeline

The backend CI workflow lives in `.github/workflows/backend-ci.yml`.

It runs on pushes and pull requests targeting `develop`, `main`, or `master`, and can also be started manually from GitHub Actions.

The pipeline:

- runs Maven tests on Java 21 with a PostgreSQL CI service
- validates `docker-compose.yml` with `docker compose config`
- builds the backend Docker image with `docker compose build backend`



## Getting started

To make it easy for you to get started with GitLab, here's a list of recommended next steps.

Already a pro? Just edit this README.md and make it your own. Want to make it easy? [Use the template at the bottom](#editing-this-readme)!

## Add your files

* [Create](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#create-a-file) or [upload](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#upload-a-file) files
* [Add files using the command line](https://docs.gitlab.com/topics/git/add_files/#add-files-to-a-git-repository) or push an existing Git repository with the following command:

```
cd existing_repo
git remote add origin https://gitlab.com/kadarahmed/sirhbackend.git
git branch -M main
git push -uf origin main
```

## Integrate with your tools

* [Set up project integrations](https://gitlab.com/kadarahmed/sirhbackend/-/settings/integrations)

## Collaborate with your team

* [Invite team members and collaborators](https://docs.gitlab.com/ee/user/project/members/)
* [Create a new merge request](https://docs.gitlab.com/ee/user/project/merge_requests/creating_merge_requests.html)
* [Automatically close issues from merge requests](https://docs.gitlab.com/ee/user/project/issues/managing_issues.html#closing-issues-automatically)
* [Enable merge request approvals](https://docs.gitlab.com/ee/user/project/merge_requests/approvals/)
* [Set auto-merge](https://docs.gitlab.com/user/project/merge_requests/auto_merge/)

## Test and Deploy

Use the built-in continuous integration in GitLab.

* [Get started with GitLab CI/CD](https://docs.gitlab.com/ee/ci/quick_start/)
* [Analyze your code for known vulnerabilities with Static Application Security Testing (SAST)](https://docs.gitlab.com/ee/user/application_security/sast/)
* [Deploy to Kubernetes, Amazon EC2, or Amazon ECS using Auto Deploy](https://docs.gitlab.com/ee/topics/autodevops/requirements.html)
* [Use pull-based deployments for improved Kubernetes management](https://docs.gitlab.com/ee/user/clusters/agent/)
* [Set up protected environments](https://docs.gitlab.com/ee/ci/environments/protected_environments.html)

***

# Editing this README

When you're ready to make this README your own, just edit this file and use the handy template below (or feel free to structure it however you want - this is just a starting point!). Thanks to [makeareadme.com](https://www.makeareadme.com/) for this template.

## Suggestions for a good README

Every project is different, so consider which of these sections apply to yours. The sections used in the template are suggestions for most open source projects. Also keep in mind that while a README can be too long and detailed, too long is better than too short. If you think your README is too long, consider utilizing another form of documentation rather than cutting out information.

## Name
Choose a self-explaining name for your project.

## Description
Let people know what your project can do specifically. Provide context and add a link to any reference visitors might be unfamiliar with. A list of Features or a Background subsection can also be added here. If there are alternatives to your project, this is a good place to list differentiating factors.

## Badges
On some READMEs, you may see small images that convey metadata, such as whether or not all the tests are passing for the project. You can use Shields to add some to your README. Many services also have instructions for adding a badge.

## Visuals
Depending on what you are making, it can be a good idea to include screenshots or even a video (you'll frequently see GIFs rather than actual videos). Tools like ttygif can help, but check out Asciinema for a more sophisticated method.

## Installation
Within a particular ecosystem, there may be a common way of installing things, such as using Yarn, NuGet, or Homebrew. However, consider the possibility that whoever is reading your README is a novice and would like more guidance. Listing specific steps helps remove ambiguity and gets people to using your project as quickly as possible. If it only runs in a specific context like a particular programming language version or operating system or has dependencies that have to be installed manually, also add a Requirements subsection.

## Usage
Use examples liberally, and show the expected output if you can. It's helpful to have inline the smallest example of usage that you can demonstrate, while providing links to more sophisticated examples if they are too long to reasonably include in the README.

## Support
Tell people where they can go to for help. It can be any combination of an issue tracker, a chat room, an email address, etc.

## Roadmap
If you have ideas for releases in the future, it is a good idea to list them in the README.

## Contributing
State if you are open to contributions and what your requirements are for accepting them.

For people who want to make changes to your project, it's helpful to have some documentation on how to get started. Perhaps there is a script that they should run or some environment variables that they need to set. Make these steps explicit. These instructions could also be useful to your future self.

You can also document commands to lint the code or run tests. These steps help to ensure high code quality and reduce the likelihood that the changes inadvertently break something. Having instructions for running tests is especially helpful if it requires external setup, such as starting a Selenium server for testing in a browser.

## Authors and acknowledgment
Show your appreciation to those who have contributed to the project.

## License
For open source projects, say how it is licensed.

## Project status
If you have run out of energy or time for your project, put a note at the top of the README saying that development has slowed down or stopped completely. Someone may choose to fork your project or volunteer to step in as a maintainer or owner, allowing your project to keep going. You can also make an explicit request for maintainers.
