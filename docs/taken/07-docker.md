# Taak 07: containers

**Doel:** de hele backend start met één `docker compose up`, en GitHub bouwt en publiceert de images automatisch op Docker Hub.

**Branch:** `feature/containers`

## Beslist voor deze taak

- **Dockerfile per service**, zoals in de cursus: `eclipse-temurin:17-jre`, `EXPOSE` met de juiste poort, de jar uit `target` kopiëren als `app.jar`, en `java -jar`. De jar wordt dus eerst met Maven gebouwd. Een `.dockerignore` per service laat enkel `target/*.jar` door.
- **Namen van de images:** `<docker-hub-naam>/shiftmee-event-service`, en zo ook voor de drie andere. De student geeft de Docker Hub-naam.
- **Enkel de gateway is van buiten bereikbaar**, op poort 8083. De drie services krijgen geen `ports`. Anders kan iemand de gateway omzeilen en zelf een `X-User-Email` kiezen. De databanken houden hun poorten, want die zijn nodig als je een service lokaal start.
- **Tijdzone:** `TZ: Europe/Brussels` bij elke service. MongoDB bewaart in UTC, dus anders verschuiven uren en datums.

## docker-compose.yml

De drie databanken blijven zoals ze zijn. Vier services komen erbij, elk met `build` en `image`, zodat je ze zelf kan bouwen of van Docker Hub kan halen.

| Service | Omgevingsvariabelen | Wacht op |
|---|---|---|
| `event-service` | `MONGODB_HOST: event-db`, `MONGODB_PORT: 27017`, `USER_SERVICE_BASEURL: user-service:8082` | `event-db` gezond |
| `registration-service` | `MYSQL_DB_HOST: registration-db`, `MYSQL_DB_PORT: 3306`, `MYSQL_DB_PASSWORD`, `EVENT_SERVICE_BASEURL: event-service:8080`, `USER_SERVICE_BASEURL: user-service:8082` | `registration-db` gezond |
| `user-service` | `MYSQL_DB_HOST: user-db`, `MYSQL_DB_PORT: 3306`, `MYSQL_DB_PASSWORD`, `ORGANIZER_EMAIL` | `user-db` gezond |
| `api-gateway` | de drie `..._BASEURL`-variabelen | de drie services gestart |

`MYSQL_DB_PASSWORD` en `ORGANIZER_EMAIL` komen uit `.env`, met dezelfde lokale standaard als nu. Binnen Docker luistert MySQL altijd op 3306; 3307 en 3308 gelden enkel op je eigen computer.

## GitHub Actions

Breid `.github/workflows/controle.yml` uit met een tweede job `publiceren`:

- start enkel na een geslaagde `controle`, en enkel bij een push naar `main`
- bouwt de jars zonder de tests te herhalen, meldt aan bij Docker Hub en publiceert de vier images met de tags `latest` en de commit
- gebruikt de secrets `DOCKERHUB_USERNAME` en `DOCKERHUB_TOKEN`

De naam van de job `controle` mag niet wijzigen: die is verplicht in de regels van `main`.

## Stappen (Claude Code)

Alles in één keer, met twee commits.

1. **Lokaal:** Dockerfiles, `.dockerignore`, `docker-compose.yml`, en in `README.md` een kort deel "Starten" met de commando's voor PowerShell. Zet in `docs/planning.md` een vinkje bij wat klaar is.
2. **Controleren:** bouw en start alles onder een eigen projectnaam (`docker compose -p shiftmee-test ...`), zodat de databanken van de student niet geraakt worden. Doorloop via `http://localhost:8083`: projecten en foto's zien, profiel maken, kandidaat stellen, goedkeuren. Controleer dat 8080, 8081 en 8082 niet bereikbaar zijn, en dat het Zomerfestival nog steeds van 10 tot 11 juli loopt en de Bar van 18u tot 22u. Ruim daarna enkel `shiftmee-test` op, met zijn volumes.
3. **GitHub:** de job `publiceren`
4. `./mvnw verify` en één regel in `docs/ai-gebruik.md`

## Niet doen

- Geen Kubernetes, OAuth2, Prometheus of health-endpoints: dat komt later.
- Geen wachtwoorden of tokens in bestanden.
- Geen wijzigingen aan Java-code.

## Klaar als

- [ ] `docker compose up -d --build` start alles en het scenario werkt via poort 8083
- [ ] Na het samenvoegen is de controle op `main` groen en staan de vier images op Docker Hub
