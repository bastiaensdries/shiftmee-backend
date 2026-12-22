# Afspraken voor AI-tools – backend

ShiftMee: vrijwilligers stellen zich kandidaat voor shiften van een project. Schoolproject van twee studenten.

## Lees eerst

- `docs/scope.md`: wat we bouwen en wat **niet**
- `docs/api.md`: de API-afspraken, ook gebruikt door de app
- `docs/class-diagram.md`: de klassen, velden en types die je moet gebruiken
- `docs/testen.md`: wat we testen en welke architectuurregels gelden
- de taak zelf: een GitHub-issue of een bestand in `docs/taken`

## Belangrijkste regel

Hou de applicatie eenvoudig. Bouw alleen wat in de taak en in `docs/scope.md` staat. Geen extra endpoints, velden, controles of libraries zonder het eerst te vragen.

## Structuur

Eén Maven-project per service, met een gezamenlijke `pom.xml` in de root:

`api-gateway/`, `event-service/`, `registration-service/`, `user-service/`

Lagen per service, in package `fact.it.<servicenaam>` (bijvoorbeeld `fact.it.eventservice`):

- `controller`: ontvangt HTTP-verzoeken, bevat geen logica, gebruikt enkel service-interfaces en DTO's
- `service`: interface, bijvoorbeeld `EventService`
- `service.impl`: de uitwerking, bijvoorbeeld `EventServiceImpl`
- `repository`: toegang tot de databank
- `model`: entiteiten, documenten en enums
- `mapper`: zet DTO's om naar entiteiten en omgekeerd; nergens anders
- `client`: oproepen naar andere services, bijvoorbeeld `UserClient`
- `config`: configuratie en voorbeelddata
- `exception`: `GlobalExceptionHandler`
- `dto`: wat binnenkomt en buitengaat; geef nooit een entiteit terug

ArchUnit controleert deze lagen bij elke test. Pas nooit een architectuurregel aan om code te doen slagen.

## Code

- Code, namen en commits in het Engels; documentatie in het Nederlands.
- Java met Spring Boot, Maven en Lombok. Injectie via de constructor (`@RequiredArgsConstructor`).
- Services spreken elkaar aan met `WebClient`, nooit via elkaars databank.
- Adressen, poorten van databanken en wachtwoorden komen uit omgevingsvariabelen: `${VAR:lokale-standaard}`.
- Fouten volgen de statuscodes in `docs/api.md`.

## Verschillen met de cursus

De cursus gebruikt Spring Boot 3.1, wij Spring Boot 4. Veel voorbeelden, ook in je eigen kennis, zijn voor versie 3. Let op:

- `spring-boot-starter-web` heet nu `spring-boot-starter-webmvc`.
- Voor `WebClient` is er `spring-boot-starter-webclient`.
- Elke technologie heeft een eigen teststarter, bijvoorbeeld `spring-boot-starter-webmvc-test`.
- `@MockBean` bestaat niet meer. Gebruik `@MockitoBean`.
- De MongoDB-verbinding staat onder `spring.mongodb.*`, niet onder `spring.data.mongodb.*`.
- Jackson 3 zit in `tools.jackson`, behalve de annotaties.
- De gateway-instellingen staan onder `spring.cloud.gateway.server.webflux.*`.
- De starter voor OAuth2 (fase 5) heet `spring-boot-starter-security-oauth2-resource-server`.

Twijfel je over een naam of versie? Zoek ze op in de officiële documentatie en gok niet.

## Wie is de gebruiker?

Services lezen het e-mailadres alleen uit de header `X-User-Email`. Lees nooit zelf een token in een service. Zie `docs/api.md`.

## Testen

Volg `docs/testen.md`. Kort:

- Schrijf eerst de test, laat ze falen, schrijf dan de code.
- Unit tests voor `service.impl`, `mapper`, `controller` en `client`. Integratietests met Testcontainers voor eigen repository-methodes en voor de hele service.
- Snel, zonder Docker: `./mvnw test`
- Volledig, met Docker Desktop: `./mvnw verify`
- Opmaak herstellen: `./mvnw spotless:apply`
- In PowerShell: `.\mvnw.cmd`. Deze commando's werken zodra taak 01 klaar is.
- Een taak is pas klaar als `./mvnw verify` slaagt. Pas een test niet aan om hem te doen slagen, tenzij de test zelf fout is; zeg dat er dan bij.

## Niet doen

- Geen wachtwoorden, sleutels of `.env` committen. Enige uitzondering: `localdev`, voor databanken op je eigen computer.
- Geen tests uitschakelen en geen grenzen voor dekking of stijl verlagen.
- `docs/api.md` en `docs/class-diagram.md` niet wijzigen zonder akkoord van beide studenten.
- Niet rechtstreeks op `main` werken.
- Geen bestanden aanpassen die niets met de taak te maken hebben.

## Werkwijze

Voor de student: `start-taak` begint of hervat een taak, `handover` draagt ze over. Beide staan in `.claude/skills`. In Claude Code typ je `/start-taak`, in OpenCode vermeld je `@start-taak`.

## Na elke taak

Leg kort uit wat de code doet en waarom, zodat de student het zelf kan uitleggen. Vul `docs/ai-gebruik.md` aan met één regel.
