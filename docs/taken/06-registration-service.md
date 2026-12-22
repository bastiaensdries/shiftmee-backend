# Taak 06: registration-service

**Doel:** een vrijwilliger stelt zich kandidaat voor een shift en ziet zijn kandidaturen. Een organisator ziet ze allemaal en keurt goed of weigert. Met tests.

**Branch:** `feature/registration-service`

Lees `docs/api.md` (deel Registrations), `docs/class-diagram.md` (deel 2 Registration, deel 5 en deel 7), `docs/scope.md` (Regels) en `docs/testen.md`. De klassen, methodes en velden staan daar vast. Dit bestand voegt enkel toe wat daar niet in staat. Volg de stijl van de event-service, en die van de user-service voor JPA.

## Beslist voor deze taak

- **Entiteit `Registration`:** tabel `registrations`, Lombok zoals `User`. `status` wordt als tekst bewaard. `shift_id` + `volunteer_email` is uniek. `motivation` is maximaal 500 tekens. `ddl-auto: update`, zoals in de user-service.
- **`createdAt`:** `LocalDateTime.now()`, afgerond op seconden.
- **Clients:** zoals `UserClient` in de event-service. Bij 404 geven `getCurrentUser` en `getEvent` `null` terug, elke andere fout wordt 503.
- **`getUsers`:** `GET /api/users?email=...&email=...`. Codeer de adressen zodat ook een `+` goed aankomt. Roep dit niet op met een lege lijst, want dan geeft de user-service 400.
- **Profielen koppelen:** altijd op e-mailadres, nooit op positie. De user-service geeft ze niet in een vaste volgorde terug.
- **Goedkeuren:** het aantal plaatsen komt uit de event-service. Is de kandidatuur al `APPROVED`, dan telt ze niet mee als extra plaats en is er geen fout.
- **Van gedacht veranderen mag:** een organisator kan `APPROVED` later nog `REJECTED` maken en omgekeerd.

| Variabele | Eigenschap | Lokaal |
|---|---|---|
| `EVENT_SERVICE_BASEURL` | `eventservice.baseurl` | `localhost:8080` |
| `USER_SERVICE_BASEURL` | `userservice.baseurl` | `localhost:8082` |

## Wat de service doet, in deze volgorde

**`getRegistrations`:** profiel opvragen, dan alle kandidaturen (organisator) of enkel de eigen (vrijwilliger). Is de lijst niet leeg, dan de profielen van de vrijwilligers in één keer opvragen.

**`createRegistration`:** profiel, project, shift in dat project, nog geen kandidaat, omzetten, `PENDING` en `createdAt` invullen, bewaren.

**`updateStatus`:** rol, status in het verzoek, kandidatuur, bij goedkeuren de vrije plaatsen, bewaren.

## Fouten

`GlobalExceptionHandler` is dezelfde als in taak 03, met dezelfde vier fouten. De service en de clients gooien `ResponseStatusException`:

| Wanneer | Code | Reden |
|---|---|---|
| geen profiel, bij opvragen of kandidaat stellen | 404 | `User not found` |
| project bestaat niet | 404 | `Event not found` |
| shift zit niet in het project | 404 | `Shift not found` |
| kandidatuur bestaat niet | 404 | `Registration not found` |
| al kandidaat voor deze shift | 409 | `Already registered for this shift` |
| geen profiel of geen organisator, bij beslissen | 403 | `Only organizers can decide on registrations` |
| status is `PENDING`, bij beslissen | 400 | `Status must be APPROVED or REJECTED` |
| aantal goedgekeurden is al `helpersNeeded` | 409 | `Shift is full` |
| user-service onbereikbaar of fout | 503 | `User service is unavailable` |
| event-service onbereikbaar of fout | 503 | `Event service is unavailable` |

| DTO | Veld | Annotatie | Tekst |
|---|---|---|---|
| `RegistrationRequest` | `eventId` | `@NotBlank` | `Event id is required` |
| | `shiftId` | `@NotBlank` | `Shift id is required` |
| | `motivation` | `@Size(max = 500)` | `Motivation can be at most 500 characters` |
| `StatusRequest` | `status` | `@NotNull` | `Status is required` |

## Stappen (Claude Code)

Alles in één keer, met vier commits. Per deel: eerst de test, zien falen, dan de code.

1. **Model, DTO's, mapper en repository:** `RegistrationMapperTest` en `RegistrationRepositoryIT` voor de drie eigen methodes
2. **Clients:** `WebClientConfig`, `UserClient`, `EventClient`, `application.yml` en `.env.example`. Test adres, header, 200, 404, 500 en onbereikbaar, en bij `getUsers` meerdere adressen en een `+`
3. **Service:** elke methode en elke rij uit de tabel "Fouten". Bij een fout wordt er niets bewaard. Test zeker ook: de laatste vrije plaats mag, daarna is het vol; weigeren mag ook als de shift vol is; en twee vrijwilligers van wie de profielen in omgekeerde volgorde terugkomen
4. **Controller, foutafhandeling en volledige weg:**
   - `RegistrationControllerTest`: elk endpoint, 401, en elke validatieregel
   - `RegistrationServiceApplicationIT`, met de clients nagemaakt: kandidaat stellen, opvragen, goedkeuren, en een tweede keer kandidaat stellen geeft 409
   - `./mvnw verify` en één regel in `docs/ai-gebruik.md`

## Niet doen

- Geen voorbeelddata, intrekken, meldingen, controle op overlappende shiften of extra endpoints.
- Geen vergrendeling voor twee organisatoren die op exact hetzelfde moment goedkeuren.
- Geen dependencies toevoegen en geen wijzigingen aan de andere services, `ArchitectureTest`, `docs/api.md` of `docs/class-diagram.md`.
- GitHub test op Java 17: geen nieuwere methodes, zoals `list.getFirst()`.

## Klaar als

- [ ] `./mvnw verify` slaagt en de controle op GitHub is groen
- [ ] Met alle services gestart, via `http://localhost:8083`: een vrijwilliger stelt zich kandidaat voor "Inschrijvingen" (1 plaats), de organisator keurt goed, en een tweede vrijwilliger goedkeuren geeft 409 `Shift is full`
