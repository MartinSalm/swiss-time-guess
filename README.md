# Swiss Time Guess

A daily guessing game: recognise a place in Switzerland from an aerial photo taken in 1946.

> **Status:** online at https://helvetigames.ch/timeguess/, with 52 places to find. Also runs locally, with Docker Compose or on a local Kubernetes cluster.

## Run it locally

Needs Docker.

```bash
docker compose --profile app up -d --build
```

Then open http://localhost:8000. The first start takes a few minutes: it downloads 312 photos from swisstopo, only once.

There is one place per day. To try another one right away (this erases the local games):

```bash
./scripts/replay.sh
```

Challenges are scheduled 7 days ahead. After that, run the first command again to schedule more.

For development, with Java 21 and Node 26:

```bash
docker compose up -d postgres
(cd backend && SPRING_PROFILES_ACTIVE=import-photos ./mvnw spring-boot:run)        # once
(cd backend && SPRING_PROFILES_ACTIVE=schedule-challenges ./mvnw spring-boot:run)  # once
(cd backend && ./mvnw spring-boot:run)
(cd frontend && npm ci && npm start)                                               # http://localhost:4200
(cd backend && ./mvnw verify)                                                      # tests, need Docker
```

## Run it on a local Kubernetes cluster

Needs Docker, [kind](https://kind.sigs.k8s.io) and `kubectl`. The manifests are in [k8s/](k8s/): `base` is the game, `local` adds what kind needs, `online` what the server needs.

```bash
# Cluster, and cloud-provider-kind for the Gateway API entry point (it controls Docker, like kind itself)
kind create cluster --name swiss-time-guess
VERSION="$(basename "$(curl -s -L -o /dev/null -w '%{url_effective}' https://github.com/kubernetes-sigs/cloud-provider-kind/releases/latest)")"
docker run -d --name cloud-provider-kind --restart unless-stopped --network host \
  -v /var/run/docker.sock:/var/run/docker.sock \
  registry.k8s.io/cloud-provider-kind/cloud-controller-manager:${VERSION}

# Images: the cluster doesn't see the images on the PC, so they are copied into it
docker build -t swiss-time-guess-backend:0.1.0 backend
docker build -t swiss-time-guess-frontend:0.1.0 frontend
kind load docker-image swiss-time-guess-backend:0.1.0 swiss-time-guess-frontend:0.1.0 --name swiss-time-guess

# Database password: created by a command, never written in a file
kubectl create secret generic database --from-literal=password="$(openssl rand -base64 24)"

# Everything else: database, API, frontend, jobs, entry point
kubectl apply -k k8s/local
kubectl create job import-photos --from=cronjob/import-photos
kubectl wait --for=condition=Complete job/import-photos --timeout=10m
kubectl create job first-run --from=cronjob/schedule-challenges

# The address to open in the browser
echo "http://127.0.0.1:$(docker port "$(docker ps -q --filter name=kindccm-gw)" 80 | head -1 | cut -d: -f2)"
```

On the first start, the API and the photo import fail a few times until PostgreSQL is ready, then succeed on their own: Kubernetes has no `depends_on`, it retries. Use `127.0.0.1`, not `localhost`. If the page doesn't answer after Docker restarts, run `docker restart cloud-provider-kind`: the port changes, so print the address again. `import-photos` is a CronJob that never runs on its own: a Job can't be changed once created, so a new image would fail to apply. The `schedule-challenges` CronJob runs every night at 01:00, Swiss time. `kind delete cluster --name swiss-time-guess` removes everything, data included.

## Online

The game runs in the namespace `swiss-time-guess` of a shared k3s server, made with Terraform in [portfolio-infra](https://github.com/MartinSalm/portfolio-infra). That repository also holds the HTTPS entry point and Argo CD, which deploys the game.

Every merge to `main` builds the images for ARM, publishes them on GHCR, and commits their tag in [k8s/online](k8s/online). [Argo CD](https://argo-cd.readthedocs.io), running in the cluster, watches that folder on `main` and applies what changed: a merge is online about 10 minutes later. It also undoes changes made by hand: to change production, change Git. CI has no access to the cluster.

The database is on the server's shared PostgreSQL, in the namespace `databases`. Once: create it before the first deploy, from portfolio-infra, then import the photos and schedule the first challenges after it.

```bash
(cd ../portfolio-infra && ./scripts/add-database.sh timeguess swiss-time-guess)
kubectl --context portfolio -n swiss-time-guess create job import-photos --from=cronjob/import-photos
kubectl --context portfolio -n swiss-time-guess create job first-run --from=cronjob/schedule-challenges
```

After a deploy that adds places, and once Argo CD shows the new version, import their photos with a new job name. A place is never the answer before its photos are in.

```bash
kubectl --context portfolio -n swiss-time-guess create job import-photos-$(date +%Y%m%d-%H%M) --from=cronjob/import-photos
```

When every place has been the answer once, the least recently used one comes back: the game never runs out.

The game lives under a path of [helvetigames.ch](https://helvetigames.ch), the domain shared by my games: the route removes `/timeguess` before the request reaches the pods, and the frontend uses relative addresses (`<base href="./">`, `api/...`), so the same image also runs at the root locally. The domain's own routes (HTTPS redirect, home page) are in portfolio-infra. The first address, https://swiss-time-guess.5-222-213-199.sslip.io, still works during the switch.

## The game

You see a well-known Swiss place from above, in black and white, as it was in 1946. You have six tries. Each wrong guess:

- shows the same place in a later year, from 1946 up to today;
- gives the distance and direction from your guess to the answer, for example `Lausanne: 84 km ↗`.

So you can narrow it down even if you don't recognise the place. And if you lose, you still get to see an airport or a suburb when it was fields.

Guesses come from a fixed list of about 150 known places (cities, lakes, resorts, airports, dams) with autocomplete. Everyone gets the same place each day.

## Scope

### First version

- One daily challenge, the same for everyone
- Six tries, with a later photo, a distance and a direction after each wrong guess
- About 150 places with autocomplete, 52 of which have photos and can be the answer
- A leaderboard without user accounts
- A result to share that doesn't reveal the answer

### Not in the first version

- User accounts
- Past challenges
- All Swiss municipalities: most are unknown to most players

## Photos

The photos come from [swisstopo](https://www.swisstopo.admin.ch), the Swiss Federal Office of Topography.

| Layer (WMTS) | Content |
|---|---|
| `ch.swisstopo.swissimage-product_1946` | [SWISSIMAGE HIST 1946](https://www.swisstopo.admin.ch/en/orthoimage-swissimage-hist-1946): 1 m resolution, all of Switzerland except some gaps near the border and in the high mountains |
| `ch.swisstopo.swissimage-product` | SWISSIMAGE Journey through time: 1926 to today, by year |

**Licence:** swisstopo's free geodata may be used, processed and published, including commercially. Naming the source is mandatory ([terms of use](https://www.swisstopo.admin.ch/en/terms-of-use-free-geodata-and-geoservices)). The game must show `Bundesamt für Landestopografie swisstopo`.

**Checked on 2026-12-19** with six places (Geneva and Zurich airports, Lausanne, Lugano, Verbier, Grande Dixence) for 1946, 1960, 1970, 1980, 1990, 2000, 2010 and today. All had usable images, except Verbier, which had none for 1990.

This leads to three rules:

1. **Choose the years per place.** Not every year exists everywhere, and some images have visible seams or marks.
2. **Never load map tiles in the browser.** A tile address contains its coordinates, so it would give the answer away. Images are prepared in advance and served under neutral names.
3. **Download each image once and store it.** swisstopo may restrict excessive use of its services.

## Architecture

| Part | Technology | On Kubernetes |
|---|---|---|
| Entry point | Gateway API: cloud-provider-kind on kind, Traefik on the server | Gateway and HTTPRoute |
| Frontend | Angular | Deployment |
| API: guesses, distances, leaderboard | Spring Boot | Deployment: 3 replicas locally, 1 online to save memory on the shared server |
| Database, including the photos | PostgreSQL with Flyway | StatefulSet with persistent storage: its own on kind, the server's shared one online |
| Daily challenge | Scheduled job | CronJob |
| Photo import from swisstopo | One-off job, started by hand | CronJob that never runs on its own |

The answer stays on the server until the game is over, and so do the photos not revealed yet.

Choices made with Kubernetes in mind:

- **The API keeps no state.** Games live in PostgreSQL, so any replica can answer any request.
- **Photos are stored in PostgreSQL** (about 250 kB each). Files would need a volume shared by all replicas, or a storage service.
- **One backend image, three uses.** `SPRING_PROFILES_ACTIVE` selects the API (no profile), `import-photos` or `schedule-challenges`. Both jobs can run again safely, and exit with an error code when they fail.
- **Configuration comes from environment variables**: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- **Containers run without root**, and the API has separate liveness and readiness endpoints under `/actuator/health`.

### Why Kubernetes

A game this small doesn't need it. Docker Compose on one server would be enough, and that's how my other project, [Swiss Rent vs Buy](https://github.com/MartinSalm/swiss-rent-vs-buy), runs. Here, the platform is the point: this project is for learning and showing how to run an application on Kubernetes, with its infrastructure written in Terraform.

## Plan

- [x] **1. Playable game, locally**: places, photo import, guesses, daily challenge, leaderboard
- [x] **2. Local Kubernetes** with [kind](https://kind.sigs.k8s.io): deployments, health probes, configuration, secrets, an entry point with the Gateway API, updates without interruption
- [x] **3. Online**: a small server created with Terraform, HTTPS, deployment from CI. The server is shared with my other sites: [portfolio-infra](https://github.com/MartinSalm/portfolio-infra)
- [ ] **4. Operations**: GitOps with Argo CD. Monitoring later, once several sites share the server. No backups: the two jobs rebuild the photos and challenges, and only the day's leaderboard would be lost
- [ ] **5. Azure** (optional): the same application on AKS, created and destroyed with Terraform

Steps 1 and 2 are free and need no account.

## Open questions

- [ ] Does a similar game already exist? A quick search found Swiss quizzes and map games, but not this one.
- [ ] Which places to add to the 52 that have photos, with the best framing and years for each
- [ ] How to keep the leaderboard fair without accounts: a nickname enters each day once, but a private window is still enough to play again under another name
- [x] Languages: French, German, Italian, English, place names included (Genf, Lac de Zurich, Lake Lucerne)
- [x] Domain: helvetigames.ch, one path per game
