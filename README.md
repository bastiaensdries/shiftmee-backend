# ShiftMee – backend

ShiftMee is een portaal voor vrijwilligers. Een organisator maakt een project (een evenement) met shiften. Vrijwilligers stellen zich kandidaat voor een shift en de organisator keurt ze goed of weigert ze.

> **Status:** de basis van de backend werkt. Alle endpoints uit [docs/api.md](docs/api.md) zijn klaar, getest en bereikbaar via de gateway. De uitbreidingen volgen.

Deze repo bevat de microservices en de API Gateway. De Flutter-app zit in [shiftmee-app](https://github.com/bastiaensdries/shiftmee-app).

## Componenten

| Component | Poort | Databank | Taak |
|---|---|---|---|
| api-gateway | 8083 | – | enige toegang voor de app |
| event-service | 8080 | MongoDB | projecten, hun shiften en alle foto's |
| registration-service | 8081 | MySQL | kandidaturen |
| user-service | 8082 | MySQL | profielen en rollen |

```mermaid
flowchart TD
    app[Flutter-app] --> gw[api-gateway :8083]
    gw --> ev[event-service :8080]
    gw --> reg[registration-service :8081]
    gw --> us[user-service :8082]
    reg -->|bestaat de shift?| ev
    reg -->|wie is dit?| us
    ev -->|is dit een organisator?| us
    ev --> mongo[(MongoDB)]
    reg --> mysql1[(MySQL registrations)]
    us --> mysql2[(MySQL users)]
```

## Starten

Je hebt Docker Desktop en Java 17 of hoger nodig. In PowerShell:

```powershell
.\mvnw.cmd package -DskipTests
docker compose up -d --build
```

Na ongeveer een minuut staan de projecten op <http://localhost:8083/events>. Enkel de gateway is bereikbaar, de services niet.

| Wat | Commando |
|---|---|
| images van Docker Hub gebruiken, zonder zelf te bouwen | `docker compose pull`, dan `docker compose up -d --no-build` |
| enkel de databanken, om een service in je IDE te starten | `docker compose up -d event-db registration-db user-db` |
| logboek van een service | `docker compose logs event-service` |
| stoppen, de gegevens blijven | `docker compose stop` |
| alles verwijderen, **ook de gegevens** | `docker compose down -v` |

Een ander wachtwoord of een andere organisator? Kopieer `.env.example` naar `.env` en pas de waarden aan. Het wachtwoord moet je vóór de eerste start kiezen: een bestaande databank behoudt het oude.

Optioneel: `npm install` (met Node.js) zet enkel de controle vóór elke commit aan. Die houdt slecht opgemaakte Java-code tegen. De services zelf hebben geen npm nodig.

## Testen

| Wat | Commando |
|---|---|
| snel, zonder Docker | `.\mvnw.cmd test` |
| alles, met Docker Desktop | `.\mvnw.cmd verify` |

GitHub Actions voert bij elke pull request de volledige controle uit. Wat we testen en welke regels gelden, staat in [docs/testen.md](docs/testen.md).

## Uitbreidingen

De basis van de opdracht is klaar, met een Dockerfile per service, `docker-compose.yml` en images die GitHub Actions op [Docker Hub](https://hub.docker.com/u/r1008683) publiceert. Van de uitbreidingen is er nog geen klaar. Deze komen nog, een voor een:

| Uitbreiding | Nummer in de opdracht | Status |
|---|---|---|
| OAuth2 via Google op de gateway | 2.1 | gepland |
| Kubernetes-manifests | 2.2 | gepland |
| Prometheus | 2.2.1 | gepland |
| Grafana | 2.2.1.1 | gepland |
| ClusterIP en NodePort | 2.2.2 | gepland |
| Rate limiting op de gateway | 2.5 | gepland |

De volgorde staat in [docs/planning.md](docs/planning.md).

## Documentatie

- [docs/scope.md](docs/scope.md): wat we bouwen en wat niet
- [docs/api.md](docs/api.md): endpoints en JSON
- [docs/class-diagram.md](docs/class-diagram.md): alle klassen en velden
- [docs/testen.md](docs/testen.md): wat we testen en welke regels automatisch gecontroleerd worden
- [docs/planning.md](docs/planning.md): taken en volgorde
- [docs/ai-gebruik.md](docs/ai-gebruik.md): hoe we AI gebruiken
- [CONTRIBUTING.md](CONTRIBUTING.md): hoe we samenwerken
- [AGENTS.md](AGENTS.md): afspraken voor AI-tools
