# API-afspraken

De app praat alleen met de gateway: `http://localhost:8083`. Wijzigingen gebeuren in overleg, en eerst hier.

## Overzicht

| Methode | Pad op de gateway | Gaat naar | Wie |
|---|---|---|---|
| GET | `/events` | event-service `/api/events` | iedereen |
| POST | `/events` | event-service `/api/events` | organisator |
| GET | `/registrations` | registration-service `/api/registrations` | ingelogd |
| POST | `/registrations` | registration-service `/api/registrations` | ingelogd |
| PUT | `/registrations/{id}` | registration-service `/api/registrations/{id}` | organisator |
| GET | `/users/me` | user-service `/api/users/me` | ingelogd |
| POST | `/users` | user-service `/api/users` | ingelogd |

Alleen tussen services, niet via de gateway: `GET /api/events/{id}` op de event-service.

## Wie is de gebruiker?

De services lezen het e-mailadres uit de header `X-User-Email`.

- **Vóór OAuth2:** Postman en de app sturen deze header zelf mee, met een testadres. Dit is niet veilig en alleen voor ontwikkeling.
- **Na OAuth2:** de app stuurt `Authorization: Bearer <id_token>`. De gateway controleert het token, verwijdert een meegestuurde `X-User-Email` en vult die zelf in vanuit het token.

De services veranderen daardoor niet. Ze sturen de header door als ze een andere service aanspreken. De rol komt altijd uit de user-service.

## Afspraken

- Datum: `2027-07-10`. Tijdstip: `2027-07-10T18:00:00` (Belgische tijd).
- Een fout heeft altijd deze vorm: `{ "message": "Shift is full" }`

| Code | Wanneer |
|---|---|
| 200 | gelukt |
| 201 | aangemaakt |
| 400 | ongeldige of ontbrekende gegevens |
| 401 | niet ingelogd |
| 403 | geen organisator |
| 404 | niet gevonden |
| 409 | kan niet: shift vol, al kandidaat of profiel bestaat al |

## Events

### GET /events → 200

```json
[
  {
    "id": "675f0c2e8f8e4a0c9b7e2f6a",
    "name": "Zomerfestival",
    "description": "Muziekfestival in het park",
    "location": "Stadspark, Turnhout",
    "date": "2027-07-10",
    "shifts": [
      {
        "id": "b7d1c1de-52a4-4a55-9d0e-0d5c1c2f8a11",
        "name": "Bar",
        "startTime": "2027-07-10T18:00:00",
        "endTime": "2027-07-10T22:00:00",
        "helpersNeeded": 5
      }
    ]
  }
]
```

### POST /events → 201

De event-service maakt de id's van het project en de shiften. Het antwoord is het aangemaakte project, in dezelfde vorm als hierboven.

```json
{
  "name": "Zomerfestival",
  "description": "Muziekfestival in het park",
  "location": "Stadspark, Turnhout",
  "date": "2027-07-10",
  "shifts": [
    {
      "name": "Bar",
      "startTime": "2027-07-10T18:00:00",
      "endTime": "2027-07-10T22:00:00",
      "helpersNeeded": 5
    }
  ]
}
```

Fouten: 400, 401, 403.

## Registrations

### GET /registrations → 200

Een vrijwilliger krijgt zijn eigen kandidaturen, een organisator krijgt ze allemaal.

```json
[
  {
    "id": 1,
    "eventId": "675f0c2e8f8e4a0c9b7e2f6a",
    "eventName": "Zomerfestival",
    "shiftId": "b7d1c1de-52a4-4a55-9d0e-0d5c1c2f8a11",
    "shiftName": "Bar",
    "startTime": "2027-07-10T18:00:00",
    "endTime": "2027-07-10T22:00:00",
    "volunteerName": "Test Vrijwilliger",
    "volunteerEmail": "vrijwilliger@example.com",
    "status": "PENDING"
  }
]
```

De namen en tijden worden bij het kandidaat stellen gekopieerd naar de eigen databank. Zo hoeft de registration-service ze niet telkens op te vragen.

Fouten: 401.

### POST /registrations → 201

```json
{
  "eventId": "675f0c2e8f8e4a0c9b7e2f6a",
  "shiftId": "b7d1c1de-52a4-4a55-9d0e-0d5c1c2f8a11"
}
```

Antwoord: de kandidatuur, in dezelfde vorm als hierboven, met status `PENDING`.

Fouten: 400, 401, 404 (project, shift of profiel bestaat niet), 409 (al kandidaat).

### PUT /registrations/{id} → 200

`status` is `APPROVED` of `REJECTED`.

```json
{ "status": "APPROVED" }
```

Antwoord: de aangepaste kandidatuur.

Fouten: 400, 401, 403, 404, 409 (shift is vol).

## Users

### GET /users/me → 200

```json
{
  "id": 1,
  "name": "Test Vrijwilliger",
  "email": "vrijwilliger@example.com",
  "role": "VOLUNTEER"
}
```

`role` is `VOLUNTEER` of `ORGANIZER`. Fouten: 401, 404 (nog geen profiel; de app roept dan `POST /users` op).

### POST /users → 201

Het e-mailadres komt uit de header en de rol is altijd `VOLUNTEER`. Stuur die dus niet mee.

```json
{ "name": "Test Vrijwilliger" }
```

Antwoord: het profiel, in dezelfde vorm als hierboven.

Fouten: 400, 401, 409.
