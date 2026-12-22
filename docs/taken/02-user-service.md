# Taak 02: user-service

**Doel:** een gebruiker kan zijn profiel opvragen, aanmaken en aanpassen, en andere services kunnen profielen opzoeken. Met tests.

**Branch:** `feature/user-service`

Lees `docs/api.md` (deel Users), `docs/class-diagram.md` (deel 2 User, deel 6 en deel 7) en `docs/testen.md`. De klassen, methodes en velden staan daar vast. Dit bestand voegt enkel toe wat daar niet in staat.

## Beslist voor deze taak

- **Tabellen:** `spring.jpa.hibernate.ddl-auto: update` in `application.yml`. Standaard maakt Spring Boot bij MySQL geen tabellen aan.
- **Entiteit `User`:** tabel `users`, met `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor` en `@AllArgsConstructor`. Geen `@Data` op een entiteit.
- **DTO's:** `@Data`, `@Builder`, `@NoArgsConstructor` en `@AllArgsConstructor`, zoals in de cursus. Geen records.
- **Rol:** `Role` wordt als tekst bewaard (`EnumType.STRING`), niet als nummer.
- **Eerste organisator:** naam `Organisator`, e-mailadres uit `ORGANIZER_EMAIL`, lokaal `organisator@example.com`.

## Endpoints

| Methode | Pad | Header `X-User-Email` | Gelukt | Fouten |
|---|---|---|---|---|
| GET | `/api/users/me` | ja | 200 | 401, 404 |
| POST | `/api/users` | ja | 201 | 400, 401, 409 |
| PUT | `/api/users/me` | ja | 200 | 400, 401, 404 |
| GET | `/api/users?email=...&email=...` | nee | 200 | 400 |

De laatste is enkel voor andere services. Een e-mailadres zonder profiel staat gewoon niet in de lijst; dat is geen fout.

## Fouten

`GlobalExceptionHandler` zet deze fouten om naar `ErrorResponse`:

| Fout | Code | `message` |
|---|---|---|
| `MissingRequestHeaderException` | 401 | `Not logged in` |
| `MethodArgumentNotValidException` | 400 | de tekst van de eerste ongeldige regel |
| `HttpMessageNotReadableException` | 400 | `Invalid request body` |
| `MissingServletRequestParameterException` | 400 | `Missing parameter: email` |
| `ResponseStatusException` | de code uit de fout | de reden uit de fout |

De service gooit `ResponseStatusException` met `User not found` (404) of `User already exists` (409). Andere fouten laten we aan Spring over. Maak dus geen handler voor `Exception`: die zou ook van een onbekend pad een 500 maken.

`UserRequest.name` krijgt `@NotBlank(message = "Name is required")` en `@Size(max = 100, message = "Name can be at most 100 characters")`. Zet die teksten er altijd bij: de standaardteksten hangen af van de taal van de computer, en dan kan een test lokaal slagen en op GitHub falen.

## Stappen

Per stap: eerst de test, zien falen, dan de code. Na elke stap slaagt `./mvnw test` en volgt één commit. Er werkt altijd maar één tool tegelijk in deze map.

Pad voor code: `user-service/src/main/java/fact/it/userservice/`. Pad voor tests: `user-service/src/test/java/fact/it/userservice/`.

### Stap 1: model en DTO's (OpenCode)

- `model/Role.java`, `model/User.java`
- `dto/UserRequest.java`, `dto/UserResponse.java`, `dto/ErrorResponse.java`

Geen tests: hier zit geen logica in. `email` is uniek. `email`, `name` en `role` zijn verplicht in de databank, `name` is maximaal 100 tekens.

### Stap 2: mapper (OpenCode)

- test `mapper/UserMapperTest.java`, daarna `mapper/UserMapper.java`

Test elk veld van `toEntity`, `updateEntity` en `toResponse`, ook met `phone` en `imageUrl` op `null`. `toEntity` vult `role` niet in, dat doet de service. `updateEntity` laat `id`, `email` en `role` ongemoeid en maakt een weggelaten veld leeg.

### Stap 3: repository en tabel (Claude Code)

- test `repository/UserRepositoryIT.java`, daarna `repository/UserRepository.java`
- `user-service/src/main/resources/application.yml`: `ddl-auto`

`@DataJpaTest` met Testcontainers, zoals in `UserServiceApplicationIT`. Test de drie eigen methodes, ook wanneer er niets gevonden wordt. Deze stap controleer je met `./mvnw verify`.

### Stap 4: service (Claude Code)

- test `service/impl/UserServiceImplTest.java`, daarna `service/UserService.java` en `service/impl/UserServiceImpl.java`

Mockito voor de repository, de echte mapper. Test elke methode en elke fout. Test zeker dat een nieuwe gebruiker altijd `VOLUNTEER` is, dat het e-mailadres uit de header komt, en dat er bij 409 niets bewaard wordt.

### Stap 5: controller en fouten (Claude Code)

- test `controller/UserControllerTest.java`, daarna `controller/UserController.java` en `exception/GlobalExceptionHandler.java`

`@WebMvcTest(UserController.class)` met `@MockitoBean UserService`. Test per endpoint de statuscode en de JSON, en elke rij uit de tabel "Fouten". Controleer telkens ook `message`.

### Stap 6: eerste organisator (OpenCode)

- test `config/DataLoaderTest.java`, daarna `config/DataLoader.java`
- `application.yml`: `organizer.email: ${ORGANIZER_EMAIL:organisator@example.com}`
- `.env.example`: `ORGANIZER_EMAIL`, onder een kop voor de user-service

`DataLoader` implementeert `CommandLineRunner`. Bestaat het e-mailadres al, dan doet hij niets. Schrijf de constructor hier zelf uit, met `@Value("${organizer.email}")` bij de parameter: `@RequiredArgsConstructor` neemt `@Value` niet over. Test beide gevallen: bestaat nog niet, bestaat al.

### Stap 7: volledige weg en afronden (Claude Code)

- `UserServiceApplicationIT.java` uitbreiden: profiel aanmaken, opvragen en aanpassen via HTTP met `MockMvc`, en nakijken dat de eerste organisator in de databank zit
- `./mvnw verify`
- één regel in `docs/ai-gebruik.md`

## Let op: Spring Boot 4

| Annotatie | Package |
|---|---|
| `@WebMvcTest`, `@AutoConfigureMockMvc` | `org.springframework.boot.webmvc.test.autoconfigure` |
| `@DataJpaTest` | `org.springframework.boot.data.jpa.test.autoconfigure` |
| `@MockitoBean` | `org.springframework.test.context.bean.override.mockito` |

- `ErrorResponse` bestaat ook in Spring zelf (`org.springframework.web.ErrorResponse`). Gebruik altijd die uit ons `dto`-package.
- Alles wat je nodig hebt, staat al in `user-service/pom.xml`. Voeg geen dependencies toe.
- GitHub test op Java 17. Gebruik geen nieuwere methodes, zoals `list.getFirst()`.

## Niet doen

- Geen gateway-routes, OAuth2, `WebClient`, Dockerfile of extra endpoints.
- Geen wijzigingen aan de root-`pom.xml`, `ArchitectureTest` of de andere services.

## Klaar als

- [ ] `./mvnw verify` slaagt met Docker Desktop
- [ ] De controle op GitHub is groen
- [ ] Zelf geprobeerd in Postman op poort 8082: profiel aanmaken, opvragen, aanpassen, en een verzoek zonder `X-User-Email` geeft 401
- [ ] De student kan uitleggen welke weg een `POST /api/users` aflegt, van controller tot databank
