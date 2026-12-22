# Taak 05: api-gateway

**Doel:** alle 10 endpoints uit `docs/api.md` zijn bereikbaar via poort 8083. De app hoeft zo maar één adres te kennen.

**Branch:** `feature/api-gateway`

Lees `docs/api.md` (deel Overzicht) en `docs/class-diagram.md` (deel 8).

## Beslist voor deze taak

- De routes staan in `api-gateway/src/main/resources/application.yml`, onder `spring.cloud.gateway.server.webflux`. Er komt geen Java-code bij.
- Eén `default-filter` voor alle routes: `PrefixPath=/api`. Zo wordt `/events` bij de service `/api/events`.
- Elke route noemt het exacte pad én de methode. Alles wat niet in de tabel staat, geeft 404.
- Adressen komen uit omgevingsvariabelen, zonder `http://`, zoals `USER_SERVICE_BASEURL` in de event-service.

## Routes

| Methode | Pad op de gateway | Service |
|---|---|---|
| GET, POST | `/events` | event-service |
| POST | `/images` | event-service |
| GET | `/images/{id}` | event-service |
| GET, POST | `/registrations` | registration-service |
| PUT | `/registrations/{id}` | registration-service |
| POST | `/users` | user-service |
| GET, PUT | `/users/me` | user-service |

Niet bereikbaar via de gateway, want enkel voor services onderling: `GET /events/{id}` en `GET /users?email=...`.

| Variabele | Lokaal |
|---|---|
| `EVENT_SERVICE_BASEURL` | `localhost:8080` |
| `REGISTRATION_SERVICE_BASEURL` | `localhost:8081` |
| `USER_SERVICE_BASEURL` | `localhost:8082` |

## Stappen (Claude Code)

Alles in één keer.

1. `ApiGatewayApplicationIT.java` uitbreiden en zien falen. Start de gateway op een vrije poort (`RANDOM_PORT`) met drie nagemaakte services: de `HttpServer` van Java zelf, elk op een vrije poort. Die antwoorden met hun naam, de methode, het pad en de waarde van `X-User-Email`. Geef hun adressen door met `@DynamicPropertySource`. Test met een geparametriseerde test:
   - alle 10 endpoints komen bij de juiste service aan, op het juiste pad en met `X-User-Email`
   - `GET /events/1`, `GET /users?email=a@example.com` en `DELETE /events` geven 404 en bereiken geen enkele service
2. `application.yml` van de api-gateway: de routes, `default-filters` en de adressen
3. `.env.example`: de variabelen onder een kop voor de api-gateway. `USER_SERVICE_BASEURL` staat er al: vermeld dat de gateway ze ook gebruikt.
4. `./mvnw verify` en één regel in `docs/ai-gebruik.md`

De registration-service heeft nog geen endpoints. Haar routes komen er nu al bij en worden enkel met de nagemaakte service getest.

## Niet doen

- Geen OAuth2, rate limiting, CORS of Dockerfile: dat komt later.
- Geen dependencies toevoegen en geen wijzigingen aan de andere services.

## Klaar als

- [ ] `./mvnw verify` slaagt en de controle op GitHub is groen
- [ ] Met de event-service en de user-service gestart: `http://localhost:8083/events` toont de projecten, en de foto's zijn zichtbaar via `http://localhost:8083/images/...`
