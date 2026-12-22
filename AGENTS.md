# Afspraken voor AI-tools – backend

ShiftMee: vrijwilligers stellen zich kandidaat voor shiften van een project. Schoolproject van twee studenten.

## Lees eerst

- `docs/scope.md`: wat we bouwen en wat **niet**
- `docs/api.md`: de API-afspraken, ook gebruikt door de app
- `docs/class-diagram.md`: de klassen, velden en types die je moet gebruiken
- het GitHub-issue waaraan je werkt

## Belangrijkste regel

Hou de applicatie eenvoudig. Bouw alleen wat in het issue en in `docs/scope.md` staat. Geen extra endpoints, velden, controles of libraries zonder het eerst te vragen.

## Structuur

Eén Maven-project per service, met een gezamenlijke `pom.xml` in de root:

`api-gateway/`, `event-service/`, `registration-service/`, `user-service/`

Lagen per service, in package `fact.it.<servicenaam>` (bijvoorbeeld `fact.it.eventservice`):

- `controller`: ontvangt HTTP-verzoeken, bevat geen logica
- `service`: interface, bijvoorbeeld `EventService`
- `service.impl`: de uitwerking, bijvoorbeeld `EventServiceImpl`
- `repository`: toegang tot de databank
- `model`: entiteiten of documenten
- `client`: oproepen naar andere services, bijvoorbeeld `UserClient`
- `config`: configuratie en voorbeelddata
- `exception`: `GlobalExceptionHandler`
- `dto`: wat binnenkomt en buitengaat; geef nooit een entiteit terug

## Code

- Code, namen en commits in het Engels; documentatie in het Nederlands.
- Java met Spring Boot, Maven en Lombok. Injectie via de constructor (`@RequiredArgsConstructor`).
- Services spreken elkaar aan met `WebClient`, nooit via elkaars databank.
- Adressen, poorten van databanken en wachtwoorden komen uit omgevingsvariabelen: `${VAR:lokale-standaard}`.
- Fouten volgen de statuscodes in `docs/api.md`.

## Wie is de gebruiker?

Services lezen het e-mailadres alleen uit de header `X-User-Email`. Lees nooit zelf een token in een service. Zie `docs/api.md`.

## Testen

- Elke serviceklasse krijgt unit tests met JUnit 5 en Mockito (Arrange, Act, Assert).
- Elke service krijgt minstens één integratietest met een echte databank via Testcontainers.
- Commando voor alles, vanaf de root (werkt zodra de Maven-structuur er staat): `./mvnw verify`
- Een taak is pas klaar als dit slaagt. Pas een test niet aan om hem te doen slagen, tenzij de test zelf fout is; zeg dat er dan bij.

## Niet doen

- Geen wachtwoorden, sleutels of `.env` committen.
- `docs/api.md` en `docs/class-diagram.md` niet wijzigen zonder akkoord van beide studenten.
- Niet rechtstreeks op `main` werken.
- Geen bestanden aanpassen die niets met de taak te maken hebben.

## Na elke taak

Leg kort uit wat de code doet en waarom, zodat de student het zelf kan uitleggen. Vul `docs/ai-gebruik.md` aan met één regel.
