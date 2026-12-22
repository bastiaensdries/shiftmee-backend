# Taak 03: event-service, projecten en shiften

**Doel:** iedereen kan de projecten met hun shiften opvragen, en een organisator kan een project aanmaken. Met tests. Foto's komen in taak 04.

**Branch:** `feature/event-service`

Lees `docs/api.md` (deel Events), `docs/class-diagram.md` (deel 2 Event, Location en Shift, deel 4 zonder foto's, en deel 7) en `docs/testen.md`. De klassen, methodes en velden staan daar vast. Dit bestand voegt enkel toe wat daar niet in staat. De user-service is het voorbeeld voor de stijl van code en tests.

## Beslist voor deze taak

- **Document `Event`:** `@Document("events")`, met `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor` en `@AllArgsConstructor`. `Location` en `Shift` krijgen dezelfde Lombok-annotaties, maar geen `@Document`: ze zitten in het document van `Event`.
- **DTO's:** `@Data`, `@Builder`, `@NoArgsConstructor` en `@AllArgsConstructor`. Geen records.
- **Id's:** MongoDB maakt de id van een project. De service geeft elke shift een eigen id met `UUID.randomUUID().toString()`. De mapper vult geen id's in.
- **Datums en uren:** `EventServiceImpl` controleert ze, na de rol. Een annotatie kijkt naar één veld, deze regels vergelijken er twee.
- **Geen extra controles:** een shift mag buiten de datums van het project vallen, bijvoorbeeld afbraak na middernacht.
- **Geen profiel:** wie geen profiel heeft, is geen organisator en krijgt dus 403, geen 404.
- **Adres van de user-service:** omgevingsvariabele `USER_SERVICE_BASEURL`, lokaal `localhost:8082`. De waarde bevat geen `http://`, zoals in de cursus.

## Eerst overleggen: code 503

`docs/api.md` kent nog geen 503. Die wijziging vraagt het akkoord van **beide** studenten. Stap 1, 2 en 3 hangen er niet van af. **Begin pas aan stap 4 als de student zegt dat het akkoord er is.**

## Endpoints

| Methode | Pad | Header `X-User-Email` | Gelukt | Fouten |
|---|---|---|---|---|
| GET | `/api/events` | nee | 200 | |
| GET | `/api/events/{id}` | nee | 200 | 404 |
| POST | `/api/events` | ja | 201 | 400, 401, 403, 503 |

`GET /api/events/{id}` is enkel voor andere services.

## Fouten

`GlobalExceptionHandler` zet deze fouten om naar `ErrorResponse`:

| Fout | Code | `message` |
|---|---|---|
| `MissingRequestHeaderException` | 401 | `Not logged in` |
| `MethodArgumentNotValidException` | 400 | de tekst van de eerste ongeldige regel |
| `HttpMessageNotReadableException` | 400 | `Invalid request body` |
| `ResponseStatusException` | de code uit de fout | de reden uit de fout |

Andere fouten laten we aan Spring over. Maak dus geen handler voor `Exception`.

Deze `ResponseStatusException`s gooien we zelf:

| Waar | Wanneer | Code | Reden |
|---|---|---|---|
| `EventServiceImpl` | project bestaat niet | 404 | `Event not found` |
| `EventServiceImpl` | geen profiel, of rol is niet `ORGANIZER` | 403 | `Only organizers can create events` |
| `EventServiceImpl` | `endDate` valt voor `startDate` | 400 | `End date cannot be before start date` |
| `EventServiceImpl` | `endTime` valt niet na `startTime` | 400 | `Shift end time must be after start time` |
| `UserClient` | user-service onbereikbaar, of een andere fout dan 404 | 503 | `User service is unavailable` |

## Validatie

Zet de tekst er altijd bij: de standaardtekst hangt af van de taal van de computer.

| DTO | Veld | Annotatie | Tekst |
|---|---|---|---|
| `EventRequest` | `name` | `@NotBlank` | `Name is required` |
| | | `@Size(max = 100)` | `Name can be at most 100 characters` |
| | `description` | `@NotBlank` | `Description is required` |
| | | `@Size(max = 2000)` | `Description can be at most 2000 characters` |
| | `location` | `@NotNull` en `@Valid` | `Location is required` |
| | `startDate` | `@NotNull` | `Start date is required` |
| | `endDate` | `@NotNull` | `End date is required` |
| | `contactEmail` | `@NotBlank` | `Contact email is required` |
| | `shifts` | `@NotEmpty` en `@Valid` | `At least one shift is required` |
| `LocationDto` | `name` | `@NotBlank` | `Location name is required` |
| | `postalCode` | `@NotBlank` | `Postal code is required` |
| | `city` | `@NotBlank` | `City is required` |
| `ShiftRequest` | `name` | `@NotBlank` | `Shift name is required` |
| | | `@Size(max = 100)` | `Shift name can be at most 100 characters` |
| | `description` | `@Size(max = 1000)` | `Shift description can be at most 1000 characters` |
| | `startTime` | `@NotNull` | `Shift start time is required` |
| | `endTime` | `@NotNull` | `Shift end time is required` |
| | `helpersNeeded` | `@Min(1)` | `At least one helper is needed` |

Zonder `@Valid` op `location` en `shifts` controleert Spring de velden daarbinnen niet. `@Valid` zelf heeft geen tekst. Velden die niet in de tabel staan, krijgen geen annotatie.

## Stappen

Per stap: eerst de test, zien falen, dan de code. Na elke stap slaagt `./mvnw test` en volgt één commit. Er werkt altijd maar één tool tegelijk in deze map.

- **OpenCode doet stap 1, 2 en 3**, één stap per keer, en commit niet. Claude Code kijkt elke stap na en commit ze.
- **Claude Code doet stap 4 tot 7** en bouwt stap 1, 2 en 3 niet zelf.

Pad voor code: `event-service/src/main/java/fact/it/eventservice/`. Pad voor tests: `event-service/src/test/java/fact/it/eventservice/`.

### Stap 1: model, DTO's en repository (OpenCode)

- `model/Event.java`, `model/Location.java`, `model/Shift.java`
- `dto/EventRequest.java`, `dto/ShiftRequest.java`, `dto/LocationDto.java`
- `dto/EventResponse.java`, `dto/ShiftResponse.java`
- `dto/UserResponse.java`: enkel `String email` en `String role`
- `dto/ErrorResponse.java`: zoals in de user-service
- `repository/EventRepository.java`: `extends MongoRepository<Event, String>`, zonder eigen methodes

Geen tests: hier zit geen logica in. De annotaties uit "Validatie" komen er nu al bij en worden in stap 6 getest. `Event.id` krijgt `@Id` uit `org.springframework.data.annotation`, niet die uit `jakarta.persistence`.

### Stap 2: mapper (OpenCode)

- test `mapper/EventMapperTest.java`, daarna `mapper/EventMapper.java`

Publieke methodes: `toEntity(EventRequest)` en `toResponse(Event)`. Private hulpmethodes voor `Location` en `Shift` mogen.

Test elk veld van beide methodes, ook van de locatie en van elke shift, met twee shiften in een vaste volgorde. Test ook met de niet-verplichte velden op `null`: `imageUrl` van het project, `street`, en `description`, `meetingPoint` en `imageUrl` van een shift. Na `toEntity` zijn de id's van het project en van de shiften `null`. Schrijf geen controles op `null` voor `location` of `shifts`: die zijn verplicht.

### Stap 3: voorbeeldprojecten (OpenCode)

- test `config/DataLoaderTest.java`, daarna `config/DataLoader.java`

`DataLoader` implementeert `CommandLineRunner` en gebruikt `@RequiredArgsConstructor`, want er is geen `@Value`. Is `eventRepository.count()` groter dan 0, dan doet hij niets. Anders bewaart hij beide projecten met één `saveAll`. Elke shift krijgt hier een id met `UUID.randomUUID().toString()`.

| Veld | Project 1 | Project 2 |
|---|---|---|
| `name` | Zomerfestival | Buurtloop |
| `description` | Muziekfestival in het park | Loopwedstrijd voor jong en oud |
| `location` | Stadspark, Parklaan 1, 2300 Turnhout | Sporthal, geen straat, 2300 Turnhout |
| `startDate` | 2027-07-10 | 2027-05-22 |
| `endDate` | 2027-07-11 | 2027-05-22 |
| `contactEmail` | organisator@example.com | organisator@example.com |

| Project | Shift | `description` | `startTime` | `endTime` | `helpersNeeded` | `meetingPoint` |
|---|---|---|---|---|---|---|
| Zomerfestival | Bar | Drank uitschenken en glazen ophalen | 2027-07-10T18:00 | 2027-07-10T22:00 | 5 | Infostand |
| Zomerfestival | Afbraak | Tenten en tafels opruimen | 2027-07-11T22:00 | 2027-07-12T02:00 | 8 | Hoofdpodium |
| Buurtloop | Inschrijvingen | leeg | 2027-05-22T08:00 | 2027-05-22T10:00 | 1 | leeg |
| Buurtloop | Bevoorrading | Water uitdelen aan de lopers | 2027-05-22T09:30 | 2027-05-22T12:30 | 3 | leeg |

"Leeg" en "geen straat" betekenen `null`. Elke `imageUrl` is `null`.

Test beide gevallen. Geen projecten: beide worden bewaard met de juiste namen en shiften, en alle vier de shiften hebben een verschillende id. Wel al een project: er wordt niets bewaard.

### Stap 4: user-service aanspreken (Claude Code)

Pas na het akkoord over 503.

- `docs/api.md`, als aparte commit: in de tabel met codes `503`, "een andere service is niet bereikbaar of geeft een fout", en 503 bij de fouten van `POST /events`
- `application.yml`: `userservice.baseurl: ${USER_SERVICE_BASEURL:localhost:8082}`
- `.env.example`: `USER_SERVICE_BASEURL`, onder de kop van de event-service
- `config/WebClientConfig.java`: een bean `WebClient`, gebouwd met de `WebClient.Builder` van Spring Boot
- test `client/UserClientTest.java`, daarna `client/UserClient.java`

Schrijf de constructor van `UserClient` zelf uit, met de `WebClient` en `@Value("${userservice.baseurl}")`. De oproep:

```java
return webClient
        .get()
        .uri("http://" + userServiceBaseUrl + "/api/users/me")
        .header("X-User-Email", userEmail)
        .retrieve()
        .bodyToMono(UserResponse.class)
        .onErrorComplete(WebClientResponseException.NotFound.class)
        .onErrorMap(
                WebClientException.class,
                exception ->
                        new ResponseStatusException(
                                HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable"))
        .block();
```

Bij 404 geeft `getCurrentUser` dus `null` terug: er is geen profiel. De volgorde telt: eerst 404 opvangen, dan pas de andere fouten.

Test met een nagemaakte `ExchangeFunction`, zonder netwerk:

- de methode, de volledige URL en de header `X-User-Email` van het verzoek
- 200: `email` en `role` zijn ingevuld, en de andere velden uit het antwoord van de user-service storen niet
- 404: het resultaat is `null`
- 500: `ResponseStatusException` met 503 en de juiste reden
- onbereikbaar: idem. Laat de `ExchangeFunction` hiervoor zelf een `WebClientRequestException` teruggeven. Een gewone `ConnectException` wordt enkel door de echte verbinding omgezet.

### Stap 5: service (Claude Code)

- test `service/impl/EventServiceImplTest.java`, daarna `service/EventService.java` en `service/impl/EventServiceImpl.java`

Mockito voor `EventRepository` en `UserClient`, de echte mapper. `createEvent` werkt in deze volgorde: rol nakijken, datums en uren nakijken, omzetten, id's van de shiften invullen, bewaren.

Test elke methode en elke fout. Zeker ook:

- elke shift krijgt een eigen id
- vrijwilliger en geen profiel (`null`): 403
- een vrijwilliger met foute datums krijgt 403, geen 400
- `endDate` gelijk aan `startDate` mag, een dag ervoor niet
- `endTime` gelijk aan `startTime` mag niet, na middernacht wel
- een fout in de tweede shift wordt ook gevonden
- een 503 uit `UserClient` komt ongewijzigd door
- bij elke fout wordt er niets bewaard

### Stap 6: controller en fouten (Claude Code)

- test `controller/EventControllerTest.java`, daarna `controller/EventController.java` en `exception/GlobalExceptionHandler.java`

`@WebMvcTest(EventController.class)` met `@MockitoBean EventService`. Test per endpoint de statuscode en de volledige JSON, elke rij uit de eerste tabel onder "Fouten" en elke rij uit "Validatie". Controleer telkens ook `message`. Gebruik voor de validatie een geparametriseerde test, met telkens maar één fout in het verzoek: bij meerdere fouten ligt de volgorde niet vast. Beide GET-endpoints werken zonder `X-User-Email`.

### Stap 7: volledige weg en afronden (Claude Code)

- `EventServiceApplicationIT.java` uitbreiden, met `MockMvc` en `@MockitoBean UserClient`, want de user-service draait hier niet:
  - de twee voorbeeldprojecten zitten in de databank
  - als organisator een project aanmaken, het terugvinden in de lijst en via zijn id, met dezelfde datums, uren en id's van de shiften
- `./mvnw verify`
- één regel in `docs/ai-gebruik.md`

De tests delen één databank. Reken dus niet op een vast aantal projecten of op een volgorde in de lijst.

## Let op: Spring Boot 4

| Klasse of annotatie | Package |
|---|---|
| `@WebMvcTest`, `@AutoConfigureMockMvc` | `org.springframework.boot.webmvc.test.autoconfigure` |
| `@MockitoBean` | `org.springframework.test.context.bean.override.mockito` |
| `WebClient`, `ExchangeFunction`, `ClientResponse`, `WebClientException` | `org.springframework.web.reactive.function.client` |
| `@Document` | `org.springframework.data.mongodb.core.mapping` |

- `ErrorResponse` bestaat ook in Spring zelf. Gebruik altijd die uit ons `dto`-package.
- Alles wat je nodig hebt, staat al in `event-service/pom.xml`. Voeg geen dependencies toe.
- GitHub test op Java 17. Gebruik geen nieuwere methodes, zoals `list.getFirst()`.

## Niet doen

- Geen klassen voor foto's (`Image...`), gateway-routes, OAuth2, Dockerfile of extra endpoints.
- Geen eigen controle van `contactEmail`, geen sortering en geen filters.
- Geen wijzigingen aan de root-`pom.xml`, `ArchitectureTest` of de andere services.

## Klaar als

- [ ] `./mvnw verify` slaagt met Docker Desktop
- [ ] De controle op GitHub is groen
- [ ] Zelf geprobeerd in Postman op poort 8080, met de user-service op 8082:
  - [ ] `GET /api/events` toont de twee voorbeeldprojecten
  - [ ] `POST /api/events` als `organisator@example.com` geeft 201
  - [ ] zonder `X-User-Email` geeft 401, met een onbekend e-mailadres 403
  - [ ] met de user-service gestopt geeft 503
- [ ] De student kan uitleggen hoe de event-service weet of iemand organisator is, en wat er gebeurt als de user-service niet antwoordt
