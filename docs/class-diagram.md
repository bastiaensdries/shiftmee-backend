# Klassendiagram

Dit document toont welke klassen en velden er nodig zijn. Het hoort bij [api.md](api.md) (de JSON) en [scope.md](scope.md) (wat we wel en niet bouwen).

**Voor AI-tools:** gebruik exact deze klassen, namen en types. Voeg niets toe zonder het eerst te vragen. Spreken dit document en `api.md` elkaar tegen? Meld het en kies niet zelf.

**Leeswijzer:** bij de controllers, services en mappers in deel 4, 5 en 6 staan bij lange methodes enkel de types van de parameters. De eerste `String` is daar altijd `userEmail`, uit de header `X-User-Email`.

## 1. Overzicht: wat we bewaren

Een volle lijn is een relatie binnen één service. Een stippellijn is een verwijzing naar een andere service of naar een foto. Daar bestaat geen foreign key voor: we bewaren enkel de id, het e-mailadres of het pad.

```mermaid
classDiagram
    direction LR
    namespace event_service {
        class Event {
            String id
            String name
            String description
            Location location
            LocalDate startDate
            LocalDate endDate
            String contactEmail
            String imageUrl
            List~Shift~ shifts
        }
        class Location {
            String name
            String street
            String postalCode
            String city
        }
        class Shift {
            String id
            String name
            String description
            LocalDateTime startTime
            LocalDateTime endTime
            int helpersNeeded
            String meetingPoint
            String imageUrl
        }
        class Image {
            String id
            String contentType
            byte[] data
        }
    }
    namespace registration_service {
        class Registration {
            Long id
            String eventId
            String eventName
            String shiftId
            String shiftName
            LocalDateTime startTime
            LocalDateTime endTime
            String volunteerEmail
            String motivation
            RegistrationStatus status
            LocalDateTime createdAt
        }
        class RegistrationStatus {
            <<enumeration>>
            PENDING
            APPROVED
            REJECTED
        }
    }
    namespace user_service {
        class User {
            Long id
            String email
            String name
            String phone
            String imageUrl
            Role role
        }
        class Role {
            <<enumeration>>
            VOLUNTEER
            ORGANIZER
        }
    }
    Event "1" *-- "1" Location
    Event "1" *-- "1..*" Shift
    RegistrationStatus <-- Registration
    Role <-- User
    Registration "0..*" ..> "1" Shift : eventId + shiftId
    Registration "0..*" ..> "1" User : volunteerEmail
    Event ..> Image : imageUrl
    Shift ..> Image : imageUrl
    User ..> Image : imageUrl
```

## 2. Velden

### Event (MongoDB, collectie `events`)

| Veld | Type | Verplicht | Uitleg |
|---|---|---|---|
| id | String | automatisch | ObjectId van MongoDB |
| name | String | ja | max. 100 tekens |
| description | String | ja | max. 2000 tekens |
| location | Location | ja | zit in hetzelfde document |
| startDate | LocalDate | ja | |
| endDate | LocalDate | ja | gelijk aan `startDate` bij één dag, nooit ervoor |
| contactEmail | String | ja | voor vragen van vrijwilligers |
| imageUrl | String | nee | foto van het project |
| shifts | List\<Shift\> | ja | minstens één; zit in hetzelfde document |

### Location (deel van Event)

| Veld | Type | Verplicht | Uitleg |
|---|---|---|---|
| name | String | ja | bijvoorbeeld "Stadspark" |
| street | String | nee | straat en nummer |
| postalCode | String | ja | |
| city | String | ja | |

### Shift (deel van Event)

| Veld | Type | Verplicht | Uitleg |
|---|---|---|---|
| id | String | automatisch | UUID, gemaakt door de event-service |
| name | String | ja | bijvoorbeeld "Bar"; max. 100 tekens |
| description | String | nee | wat je doet; max. 1000 tekens |
| startTime | LocalDateTime | ja | |
| endTime | LocalDateTime | ja | na `startTime`; mag na middernacht vallen |
| helpersNeeded | int | ja | minstens 1 |
| meetingPoint | String | nee | waar je je aanmeldt, bijvoorbeeld "Infostand" |
| imageUrl | String | nee | foto van de shift |

### Image (MongoDB, collectie `images`)

| Veld | Type | Verplicht | Uitleg |
|---|---|---|---|
| id | String | automatisch | UUID, zodat het adres niet te raden is |
| contentType | String | ja | `image/jpeg` of `image/png` |
| data | byte[] | ja | max. 5 MB |

### Registration (MySQL, tabel `registrations`)

| Veld | Type | Verplicht | Uitleg |
|---|---|---|---|
| id | Long | automatisch | |
| eventId, shiftId | String | ja | verwijzing naar de event-service |
| eventName, shiftName | String | ja | kopie, gemaakt bij het kandidaat stellen |
| startTime, endTime | LocalDateTime | ja | kopie, gemaakt bij het kandidaat stellen |
| volunteerEmail | String | ja | verwijzing naar de user-service |
| motivation | String | nee | waarom je wil helpen; max. 500 tekens |
| status | RegistrationStatus | automatisch | begint als `PENDING` |
| createdAt | LocalDateTime | automatisch | tijdstip van de kandidatuur |

De combinatie `shiftId` + `volunteerEmail` is uniek.

### User (MySQL, tabel `users`)

| Veld | Type | Verplicht | Uitleg |
|---|---|---|---|
| id | Long | automatisch | |
| email | String | automatisch | uniek; komt uit `X-User-Email`, niet uit de body |
| name | String | ja | max. 100 tekens |
| phone | String | nee | zodat de organisator kan bellen |
| imageUrl | String | nee | profielfoto |
| role | Role | automatisch | altijd `VOLUNTEER` bij een nieuw profiel |

## 3. Hoe foto's werken

1. De app of Postman stuurt het bestand naar `POST /images`.
2. Het antwoord is een pad, bijvoorbeeld `/images/3f0e...`.
3. Dat pad komt in `imageUrl` van het project, de shift of de gebruiker.
4. De app toont de foto via het adres van de gateway + `imageUrl`.

`imageUrl` bevat dus nooit het volledige adres. Zo blijft het kloppen op een emulator, in Docker en in Kubernetes. Alle foto's zitten in MongoDB, op één plaats in de event-service. Zonder foto is `imageUrl` leeg (`null`) en toont de app een standaardafbeelding.

Spring Boot laat standaard maar 1 MB per bestand toe. Zet daarom in de event-service `spring.servlet.multipart.max-file-size=5MB` en `spring.servlet.multipart.max-request-size=6MB`.

## 4. event-service

Package `fact.it.eventservice`

Projecten:

```mermaid
classDiagram
    direction TB
    class EventController {
        +getEvents() List~EventResponse~
        +getEvent(String id) EventResponse
        +createEvent(String, EventRequest) EventResponse
    }
    class EventService {
        <<interface>>
        +getEvents() List~EventResponse~
        +getEvent(String id) EventResponse
        +createEvent(String, EventRequest) EventResponse
    }
    class EventServiceImpl
    class EventMapper {
        +toEntity(EventRequest) Event
        +toResponse(Event) EventResponse
    }
    class EventRepository {
        <<interface>>
    }
    class UserClient {
        +getCurrentUser(String userEmail) UserResponse
    }
    class DataLoader {
        +run(String[] args) void
    }
    EventController --> EventService
    EventService <|.. EventServiceImpl
    EventServiceImpl --> EventMapper
    EventServiceImpl --> EventRepository
    EventServiceImpl --> UserClient : is dit een organisator?
    EventRepository ..> Event : bewaart
    EventRepository <-- DataLoader : voorbeeldprojecten
```

Foto's:

```mermaid
classDiagram
    direction TB
    class ImageController {
        +uploadImage(String, MultipartFile) ImageResponse
        +getImage(String id) ResponseEntity
    }
    class ImageService {
        <<interface>>
        +saveImage(MultipartFile) ImageResponse
        +getImage(String id) ImageFile
    }
    class ImageServiceImpl
    class ImageMapper {
        +toFile(Image) ImageFile
        +toResponse(Image) ImageResponse
    }
    class ImageRepository {
        <<interface>>
    }
    ImageController --> ImageService
    ImageService <|.. ImageServiceImpl
    ImageServiceImpl --> ImageMapper
    ImageServiceImpl --> ImageRepository
    ImageRepository ..> Image : bewaart
```

DTO's:

```mermaid
classDiagram
    direction LR
    class EventRequest {
        String name
        String description
        LocationDto location
        LocalDate startDate
        LocalDate endDate
        String contactEmail
        String imageUrl
        List~ShiftRequest~ shifts
    }
    class ShiftRequest {
        String name
        String description
        LocalDateTime startTime
        LocalDateTime endTime
        int helpersNeeded
        String meetingPoint
        String imageUrl
    }
    class EventResponse {
        String id
        String name
        String description
        LocationDto location
        LocalDate startDate
        LocalDate endDate
        String contactEmail
        String imageUrl
        List~ShiftResponse~ shifts
    }
    class ShiftResponse {
        String id
        String name
        String description
        LocalDateTime startTime
        LocalDateTime endTime
        int helpersNeeded
        String meetingPoint
        String imageUrl
    }
    class LocationDto {
        String name
        String street
        String postalCode
        String city
    }
    class ImageResponse {
        String imageUrl
    }
    class ImageFile {
        String contentType
        byte[] data
    }
    class UserResponse {
        String email
        String role
    }
    EventRequest *-- LocationDto
    EventRequest *-- ShiftRequest
    EventResponse *-- LocationDto
    EventResponse *-- ShiftResponse
```

`ImageFile` gaat alleen van de service naar de controller, die er de foto mee terugstuurt. Het is dus geen JSON.

## 5. registration-service

Package `fact.it.registrationservice`. `Long` in `updateStatus` is de id van de kandidatuur.

```mermaid
classDiagram
    direction TB
    class RegistrationController {
        +getRegistrations(String) List~RegistrationResponse~
        +createRegistration(String, RegistrationRequest) RegistrationResponse
        +updateStatus(String, Long, StatusRequest) RegistrationResponse
    }
    class RegistrationService {
        <<interface>>
        +getRegistrations(String) List~RegistrationResponse~
        +createRegistration(String, RegistrationRequest) RegistrationResponse
        +updateStatus(String, Long, StatusRequest) RegistrationResponse
    }
    class RegistrationServiceImpl
    class RegistrationRepository {
        <<interface>>
        +findByVolunteerEmail(String volunteerEmail) List~Registration~
        +existsByShiftIdAndVolunteerEmail(String shiftId, String volunteerEmail) boolean
        +countByShiftIdAndStatus(String shiftId, RegistrationStatus status) long
    }
    class RegistrationMapper {
        +toEntity(String, RegistrationRequest, EventResponse, ShiftResponse) Registration
        +toResponse(Registration, UserResponse) RegistrationResponse
    }
    class EventClient {
        +getEvent(String eventId) EventResponse
    }
    class UserClient {
        +getCurrentUser(String userEmail) UserResponse
        +getUsers(List~String~ emails) List~UserResponse~
    }
    RegistrationController --> RegistrationService
    RegistrationService <|.. RegistrationServiceImpl
    RegistrationServiceImpl --> RegistrationMapper
    RegistrationServiceImpl --> RegistrationRepository
    RegistrationServiceImpl --> EventClient : bestaat de shift?
    RegistrationServiceImpl --> UserClient : wie is dit?
    RegistrationRepository ..> Registration : bewaart
```

DTO's:

```mermaid
classDiagram
    direction LR
    class RegistrationRequest {
        String eventId
        String shiftId
        String motivation
    }
    class StatusRequest {
        RegistrationStatus status
    }
    class RegistrationResponse {
        Long id
        String eventId
        String eventName
        String shiftId
        String shiftName
        LocalDateTime startTime
        LocalDateTime endTime
        VolunteerResponse volunteer
        String motivation
        RegistrationStatus status
        LocalDateTime createdAt
    }
    class VolunteerResponse {
        String email
        String name
        String phone
        String imageUrl
    }
    class EventResponse {
        String id
        String name
        List~ShiftResponse~ shifts
    }
    class ShiftResponse {
        String id
        String name
        LocalDateTime startTime
        LocalDateTime endTime
        int helpersNeeded
    }
    class UserResponse {
        String email
        String name
        String phone
        String imageUrl
        String role
    }
    RegistrationResponse *-- VolunteerResponse
    EventResponse *-- ShiftResponse
```

`EventResponse`, `ShiftResponse` en `UserResponse` zijn hier eigen, kleinere versies: enkel de velden die deze service nodig heeft. Services delen geen code.

Wat `RegistrationServiceImpl` doet:

- **Lijst:** een organisator krijgt alles, een vrijwilliger enkel het eigen deel. Naam, telefoon en foto komen op dat moment uit de user-service, zodat ze altijd actueel zijn.
- **Kandidaat stellen:** controleert het profiel, het project met de shift en of je nog geen kandidaat bent. Bewaart daarna met status `PENDING`.
- **Beslissen:** enkel een organisator. Goedkeuren kan zolang het aantal andere `APPROVED`-kandidaturen kleiner is dan `helpersNeeded`.

## 6. user-service

Package `fact.it.userservice`

```mermaid
classDiagram
    direction TB
    class UserController {
        +getMe(String) UserResponse
        +createUser(String, UserRequest) UserResponse
        +updateMe(String, UserRequest) UserResponse
        +getUsers(List~String~ emails) List~UserResponse~
    }
    class UserService {
        <<interface>>
        +getMe(String) UserResponse
        +createUser(String, UserRequest) UserResponse
        +updateMe(String, UserRequest) UserResponse
        +getUsers(List~String~ emails) List~UserResponse~
    }
    class UserServiceImpl
    class UserRepository {
        <<interface>>
        +findByEmail(String email) Optional~User~
        +findByEmailIn(List~String~ emails) List~User~
        +existsByEmail(String email) boolean
    }
    class UserMapper {
        +toEntity(String, UserRequest) User
        +updateEntity(User, UserRequest) void
        +toResponse(User) UserResponse
    }
    class DataLoader {
        +run(String[] args) void
    }
    class UserRequest {
        String name
        String phone
        String imageUrl
    }
    class UserResponse {
        Long id
        String email
        String name
        String phone
        String imageUrl
        Role role
    }
    UserController --> UserService
    UserService <|.. UserServiceImpl
    UserServiceImpl --> UserMapper
    UserServiceImpl --> UserRepository
    DataLoader --> UserRepository : eerste organisator
    UserRepository ..> User : bewaart
    UserController ..> UserRequest : ontvangt
    UserController ..> UserResponse : geeft terug
```

`DataLoader` maakt de eerste organisator aan met het e-mailadres uit de omgevingsvariabele `ORGANIZER_EMAIL`.

## 7. In elke service

| Klasse | Package | Taak |
|---|---|---|
| `GlobalExceptionHandler` | `exception` | zet elke fout om naar `ErrorResponse` met de juiste statuscode; een ontbrekende `X-User-Email` wordt 401 |
| `ErrorResponse` | `dto` | één veld: `String message` |
| `WebClientConfig` | `config` | maakt de `WebClient`; enkel in event-service en registration-service |

Services gooien `ResponseStatusException` (van Spring). We maken geen eigen exceptionklassen.

### Mappers

Een mapper zet een `Request` om naar een entiteit en een entiteit naar een `Response`. Alle omzettingen zitten in package `mapper`, nergens anders.

- Het zijn gewone `@Component`-klassen die we zelf schrijven, zonder MapStruct. Zo zie je wat er gebeurt en kan je ze eenvoudig testen.
- Een mapper bevat geen regels en spreekt geen repository of client aan.
- Wat niet uit het verzoek komt, vult de service in: de id's van shiften en foto's, `role`, `status` en `createdAt`.

`EventRepository` en `ImageRepository` erven van `MongoRepository`, de andere repositories van `JpaRepository`. `UserClient` en `EventClient` zitten in package `client`, `DataLoader` in `config`.

## 8. api-gateway

Package `fact.it.apigateway`

De routes staan in `application.yml`, niet in Java. De klassen regelen de login en het aantal verzoeken:

| Klasse | Package | Taak |
|---|---|---|
| `SecurityConfig` | `config` | bepaalt welke endpoints open zijn (`GET /events` en `GET /images/**`), controleert het Google-token en geeft 401 in onze vorm |
| `UserEmailFilter` | `filter` | verwijdert een meegestuurde `X-User-Email` en vult ze in vanuit het Google-token, enkel als het e-mailadres bevestigd is |
| `RateLimitFilter` | `filter` | na `UserEmailFilter`: telt de verzoeken per gebruiker, of zonder login per IP-adres, en geeft 429 als het er te veel zijn |
| `ErrorResponseWriter` | `exception` | schrijft `{ "message": "..." }` met de juiste statuscode, voor 401 en 429 |

## 9. App (Flutter)

De modellen hebben dezelfde velden als de `Response`-DTO's in dit document.

```mermaid
classDiagram
    direction LR
    class LoginScreen
    class ProfileScreen
    class EventListScreen
    class EventDetailScreen
    class RegistrationsScreen
    class UserService {
        +getMe() User
        +createUser(String name, String phone, String imageUrl) User
        +updateMe(String name, String phone, String imageUrl) User
    }
    class ImageService {
        +upload(XFile file) String
    }
    class EventService {
        +getEvents() List~Event~
    }
    class RegistrationService {
        +getRegistrations() List~Registration~
        +apply(String eventId, String shiftId, String motivation) Registration
        +updateStatus(int id, String status) Registration
    }
    class ApiClient {
        String baseUrl
        String userEmail
    }
    LoginScreen --> UserService
    ProfileScreen --> UserService
    ProfileScreen --> ImageService
    EventListScreen --> EventService
    EventDetailScreen --> RegistrationService
    RegistrationsScreen --> RegistrationService
    UserService --> ApiClient
    ImageService --> ApiClient
    EventService --> ApiClient
    RegistrationService --> ApiClient
```

- Modellen: `Event`, `Location`, `Shift`, `Registration`, `Volunteer` en `User`.
- `EventDetailScreen` krijgt het gekozen project mee van `EventListScreen` en haalt het niet opnieuw op.
- Alle methodes in de services zijn asynchroon en geven dus een `Future` terug.
- Bij OAuth2 vervangt het Google-token `userEmail` in `ApiClient`.
