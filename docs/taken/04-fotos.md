# Taak 04: foto's in de event-service

**Doel:** een foto uploaden en tonen. De twee voorbeeldprojecten krijgen meteen een foto die we zelf kiezen. Met tests, en zo eenvoudig mogelijk.

**Branch:** `feature/event-images`

Lees `docs/api.md` (deel Images), `docs/class-diagram.md` (deel 2 Image, deel 3, en deel 4 Foto's) en `docs/testen.md`. De klassen, methodes en velden staan daar vast. Dit bestand voegt enkel toe wat daar niet in staat. Volg de stijl van de code voor `Event`.

## Beslist voor deze taak

- **Document `Image`:** `@Document("images")`, met dezelfde Lombok-annotaties als `Event`. De service maakt de id met `UUID.randomUUID().toString()`.
- **JPEG of PNG:** we kijken enkel naar het type dat met het bestand meekomt (`file.getContentType()`): `image/jpeg` of `image/png`. We bekijken de inhoud van het bestand niet.
- **Maximaal 5 MB:** Spring bewaakt dit via `application.yml`. Schrijf er zelf geen controle voor.
- **Wie mag uploaden:** iedereen met een `X-User-Email`, ook zonder profiel, want een nieuwe gebruiker kiest zijn foto voor zijn profiel bestaat. Er is dus geen oproep naar de user-service.
- **Lezen van het bestand:** `file.getBytes()` kan een `IOException` geven. Zet `throws IOException` bij `saveImage` en `uploadImage`, zonder `try`/`catch`.

## Fouten

Nieuw in `GlobalExceptionHandler`:

| Fout | Code | `message` |
|---|---|---|
| `MissingServletRequestPartException` | 400 | `File is required` |
| `MaxUploadSizeExceededException` | 400 | `Image can be at most 5 MB` |

`ImageServiceImpl` gooit `ResponseStatusException`:

| Wanneer | Code | Reden |
|---|---|---|
| geen `image/jpeg` of `image/png` | 400 | `Only JPEG and PNG images are allowed` |
| foto bestaat niet | 404 | `Image not found` |

## Stappen (Claude Code)

Alles in één keer, met twee commits. Per deel: eerst de test, zien falen, dan de code.

### Deel 1: uploaden en tonen

- `model/Image.java`, `repository/ImageRepository.java`, `dto/ImageResponse.java`, `dto/ImageFile.java`
- `mapper/ImageMapper.java`: `toResponse` maakt het pad `/images/` + id
- `service/ImageService.java`, `service/impl/ImageServiceImpl.java`
- `controller/ImageController.java`: `POST /api/images` met het bestand `file` geeft 201, `GET /api/images/{id}` geeft de bytes met het juiste `Content-Type`
- `exception/GlobalExceptionHandler.java`: de twee nieuwe fouten
- `application.yml`: `spring.servlet.multipart.max-file-size: 5MB` en `max-request-size: 6MB`

Tests: `ImageMapperTest`, `ImageServiceImplTest` en `ImageControllerTest`. Test JPEG, PNG, een ander type, een onbekende id, en elke fout uit de tabellen met code en `message`. Ook 401 zonder header bij `POST`, en `GET` zonder header. `MockMvc` gebruikt de echte grens van 5 MB niet: laat de nagemaakte service in de test zelf een `MaxUploadSizeExceededException` gooien.

### Deel 2: foto's bij de voorbeeldprojecten

De student zet twee foto's klaar in `event-service/src/main/resources/images/`: `zomerfestival.jpg` en `buurtloop.png`. Ontbreken ze, stop dan en vraag erom.

- `config/DataLoader.java`: leest elke foto met `ClassPathResource`, bewaart ze via `ImageRepository` met het juiste type (`image/jpeg` voor `zomerfestival.jpg`, `image/png` voor `buurtloop.png`), en zet `/images/` + id in `imageUrl` van het project. Een mapper mag hier niet: architectuurregel 4.
- `config/DataLoaderTest.java` aanpassen: beide projecten hebben een `imageUrl` die hoort bij een bewaarde foto. De shiften blijven zonder foto. Zijn er al projecten, dan wordt er niets bewaard, ook geen foto.
- `EventServiceApplicationIT.java` uitbreiden: een foto uploaden en exact dezelfde bytes terugkrijgen, en de foto van Zomerfestival opvragen via haar `imageUrl`, met `/api` ervoor

Daarna `./mvnw verify` en één regel in `docs/ai-gebruik.md`.

## Let op

- Alles wat je nodig hebt, staat al in `event-service/pom.xml`. Voeg geen dependencies toe.
- GitHub test op Java 17. Gebruik geen nieuwere methodes, zoals `list.getFirst()`.

## Niet doen

- Geen foto's verkleinen, bewerken of verwijderen, en geen caching.
- Geen wijzigingen aan `docs/api.md`, `docs/class-diagram.md`, de root-`pom.xml`, `ArchitectureTest` of de andere services.

## Klaar als

- [ ] `./mvnw verify` slaagt met Docker Desktop
- [ ] De controle op GitHub is groen
- [ ] In de browser: `GET /api/events` toont een `imageUrl` bij beide voorbeeldprojecten, en met `/api` ervoor zie je de foto
- [ ] In Postman: een foto uploaden geeft 201, een foto van meer dan 5 MB geeft 400
