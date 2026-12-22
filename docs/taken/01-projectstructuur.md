# Taak 01: projectstructuur en automatische controle

**Doel:** een lege maar werkende structuur voor de gateway en drie microservices, die bij elke pull request automatisch gecontroleerd wordt. Er komt nog geen functionaliteit in.

**Branch:** `chore/project-structure`

## Versies

- Java 17. Spring Boot 4: de nieuwste stabiele 4.x die [start.spring.io](https://start.spring.io) als standaard aanbiedt, minstens 4.1.
- Genereer de projecten met start.spring.io en neem de versies over die daar gekozen worden, ook voor Spring Cloud en Testcontainers. **Raad geen versienummers.** Zoek de overige op in Maven Central.
- De cursus gebruikt Spring Boot 3.1. Zie "Verschillen met de cursus" in `AGENTS.md`.

## Wat er komt

### Maven

Een `pom.xml` in de root met vier modules en de Maven Wrapper. Gedeelde versies en plugins staan in de root.

| Module | Poort | Nodig |
|---|---|---|
| `event-service` | 8080 | web, validatie, MongoDB, WebClient, Lombok |
| `registration-service` | 8081 | web, validatie, JPA, MySQL, WebClient, Lombok |
| `user-service` | 8082 | web, validatie, JPA, MySQL, Lombok |
| `api-gateway` | 8083 | Spring Cloud Gateway (WebFlux) |

Voor de tests: de bijhorende teststarters, Testcontainers voor MongoDB en MySQL, en ArchUnit.

### Per service

- De `Application`-klasse in `fact.it.<servicenaam>`.
- Alle packages uit `AGENTS.md`, elk met een `package-info.java` van één zin die zegt wat erin hoort. Zo staan de lege packages in git en weet iedereen waar iets thuishoort.
- `application.yml` met de poort en de databank, via omgevingsvariabelen:

| Variabele | Service | Lokale standaard |
|---|---|---|
| `MONGODB_HOST`, `MONGODB_PORT` | event | `localhost`, `27017` (databank `eventdb`) |
| `MYSQL_DB_HOST`, `MYSQL_DB_PORT` | registration | `localhost`, `3308` (databank `registrationdb`) |
| `MYSQL_DB_HOST`, `MYSQL_DB_PORT` | user | `localhost`, `3307` (databank `userdb`) |
| `MYSQL_DB_USERNAME`, `MYSQL_DB_PASSWORD` | registration, user | `root`, `localdev` |

`localdev` is enkel voor databanken op je eigen computer. Het is het enige wachtwoord dat in de repo mag staan.

### Databanken voor lokaal gebruik

Een `docker-compose.yml` met enkel de drie databanken, op de poorten hierboven, met een vaste hoofdversie (geen `latest`), een volume en een healthcheck. De services zelf komen erbij in fase 4. Voeg een `.env.example` toe met alle variabelen.

### Tests

- `ArchitectureTest` in elke service met alle regels uit `docs/testen.md`. De packages zijn nog leeg, dus sta lege regels toe. De gateway heeft geen lagen en krijgt deze test niet.
- `<Naam>ApplicationIT` in elke module: de applicatie start op, met een echte databank via Testcontainers.
- Unit tests (`*Test`) draaien met Surefire bij `test`, integratietests (`*IT`) met Failsafe bij `verify`.

### Kwaliteit, als deel van `verify`

- **Spotless** met google-java-format in AOSP-stijl (4 spaties) voor de opmaak.
- **Checkstyle** met een klein eigen bestand: geen ongebruikte imports, geen `*`-imports, naamgeving, accolades verplicht.
- **JaCoCo** met de grenzen uit `docs/testen.md`, enkel voor `service.impl` en `mapper`.

### GitHub Actions

`.github/workflows/controle.yml`:

```yaml
name: Controle

on:
  pull_request:
  push:
    branches: [main]

permissions:
  contents: read

concurrency:
  group: controle-${{ github.ref }}
  cancel-in-progress: true

jobs:
  controle:
    runs-on: ubuntu-latest
    timeout-minutes: 20
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: 17
          cache: maven
      - name: Bouwen, testen en regels controleren
        run: bash ./mvnw --batch-mode verify
      - name: Testrapporten bewaren
        if: always()
        uses: actions/upload-artifact@v7
        with:
          name: testrapporten
          path: |
            **/target/surefire-reports
            **/target/failsafe-reports
            **/target/site/jacoco
          if-no-files-found: ignore
```

Maak `mvnw` uitvoerbaar in git: `git update-index --chmod=+x mvnw`.

## Niet doen

- Geen entiteiten, endpoints, DTO's of gateway-routes. Die horen bij de volgende taken.
- Geen Dockerfiles, Kubernetes, Eureka, config server of andere extra's.

## Klaar als

- [ ] `./mvnw test` slaagt zonder Docker
- [ ] `./mvnw verify` slaagt met Docker Desktop
- [ ] De controle op GitHub is groen
- [ ] Bewezen dat de controle werkt: maak tijdelijk een controller die een repository gebruikt, toon dat `./mvnw test` faalt, en verwijder ze weer
- [ ] De student kan uitleggen wat de root-`pom.xml`, ArchUnit en de workflow doen

## Daarna, door de student

Zet op GitHub in de regel voor `main` ook **Require status checks to pass** aan en kies `controle`. Dat kan pas nadat de controle één keer gedraaid heeft.
