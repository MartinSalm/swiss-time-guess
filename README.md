# Swiss Time Guess

A daily guessing game: recognise a place in Switzerland from an aerial photo taken in 1946.

> **Status:** planning. Nothing is built yet.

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
- About 150 places with autocomplete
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
| Frontend | Angular | Deployment |
| API: guesses, distances, leaderboard | Spring Boot | Deployment with several replicas |
| Database | PostgreSQL with Flyway | StatefulSet with persistent storage |
| Daily challenge | Scheduled job | CronJob |
| Photo import from swisstopo | One-off job | Job |

The answer stays on the server until the game is over.

### Why Kubernetes

A game this small doesn't need it. Docker Compose on one server would be enough, and that's how my other project, [Swiss Rent vs Buy](https://github.com/MartinSalm/swiss-rent-vs-buy), runs. Here, the platform is the point: this project is for learning and showing how to run an application on Kubernetes, with its infrastructure written in Terraform.

## Plan

- [ ] **1. Playable game, locally**: places, photo import, guesses, daily challenge, leaderboard
- [ ] **2. Local Kubernetes** with [kind](https://kind.sigs.k8s.io): deployments, health probes, configuration, secrets, ingress, updates without interruption
- [ ] **3. Online**: a small server created with Terraform, HTTPS, deployment from CI
- [ ] **4. Operations**: GitOps with Argo CD, monitoring with Prometheus and Grafana, backups with a restore test
- [ ] **5. Azure** (optional): the same application on AKS, created and destroyed with Terraform

Steps 1 and 2 are free and need no account.

## Open questions

- [ ] Does a similar game already exist? A quick search found Swiss quizzes and map games, but not this one.
- [ ] The list of about 150 places, with the best framing and years for each
- [ ] How to keep the leaderboard fair without accounts
- [ ] Languages: French, German, Italian, English
- [ ] Final name and domain
