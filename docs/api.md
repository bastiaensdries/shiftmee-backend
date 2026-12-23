# API-afspraken

De app praat alleen met de gateway: `http://localhost:8083`. Wijzigingen gebeuren in overleg, en eerst hier. De betekenis van elk veld en welke velden verplicht zijn, staat in [class-diagram.md](class-diagram.md).

## Overzicht

| Methode | Pad op de gateway | Gaat naar | Wie |
|---|---|---|---|
| GET | `/events` | event-service `/api/events` | iedereen |
| POST | `/events` | event-service `/api/events` | organisator |
| GET | `/images/{id}` | event-service `/api/images/{id}` | iedereen |
| POST | `/images` | event-service `/api/images` | ingelogd |
| GET | `/registrations` | registration-service `/api/registrations` | ingelogd |
| POST | `/registrations` | registration-service `/api/registrations` | ingelogd |
| PUT | `/registrations/{id}` | registration-service `/api/registrations/{id}` | organisator |
| GET | `/users/me` | user-service `/api/users/me` | ingelogd |
| POST | `/users` | user-service `/api/users` | ingelogd |
| PUT | `/users/me` | user-service `/api/users/me` | ingelogd |

Alleen tussen services, niet via de gateway:

- `GET /api/events/{id}` op de event-service: één project, 404 als het niet bestaat
- `GET /api/users?email=a@example.com&email=b@example.com` op de user-service: een lijst van profielen

## Wie is de gebruiker?

1. De app of Postman logt in bij Google en stuurt bij elk verzoek `Authorization: Bearer <id_token>`.
2. De gateway controleert het token, verwijdert een meegestuurde `X-User-Email` en vult die zelf in met het e-mailadres uit het token.
3. De services lezen het e-mailadres uit de header `X-User-Email`.

Enkel `GET /events` en `GET /images/{id}` werken zonder token. Een ongeldig of vervallen token geeft altijd 401, ook op die twee. Stuur dan geen token mee of log opnieuw in.

De services sturen de header door als ze een andere service aanspreken. De rol komt altijd uit de user-service.

## Afspraken

- Datum: `2027-07-10`. Tijdstip: `2027-07-10T18:00:00` (Belgische tijd).
- `imageUrl` is een pad op de gateway, of `null` als er geen foto is. Zet er het adres van de gateway voor.
- Een veld zonder waarde is `null` in een antwoord en mag je weglaten in een verzoek.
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
| 429 | `Too many requests`: meer dan 100 verzoeken per minuut, per gebruiker of zonder login per IP-adres |
| 503 | een andere service is niet bereikbaar of geeft een fout |

## Events

### GET /events → 200

```json
[
  {
    "id": "675f0c2e8f8e4a0c9b7e2f6a",
    "name": "Zomerfestival",
    "description": "Muziekfestival in het park",
    "location": {
      "name": "Stadspark",
      "street": "Parklaan 1",
      "postalCode": "2300",
      "city": "Turnhout"
    },
    "startDate": "2027-07-10",
    "endDate": "2027-07-11",
    "contactEmail": "organisator@example.com",
    "imageUrl": "/images/3f0e6a52-8f0b-4d57-9a53-6a4c1f1f7c10",
    "shifts": [
      {
        "id": "b7d1c1de-52a4-4a55-9d0e-0d5c1c2f8a11",
        "name": "Bar",
        "description": "Drank uitschenken en glazen ophalen",
        "startTime": "2027-07-10T18:00:00",
        "endTime": "2027-07-10T22:00:00",
        "helpersNeeded": 5,
        "meetingPoint": "Infostand",
        "imageUrl": null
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
  "location": {
    "name": "Stadspark",
    "street": "Parklaan 1",
    "postalCode": "2300",
    "city": "Turnhout"
  },
  "startDate": "2027-07-10",
  "endDate": "2027-07-11",
  "contactEmail": "organisator@example.com",
  "imageUrl": "/images/3f0e6a52-8f0b-4d57-9a53-6a4c1f1f7c10",
  "shifts": [
    {
      "name": "Bar",
      "description": "Drank uitschenken en glazen ophalen",
      "startTime": "2027-07-10T18:00:00",
      "endTime": "2027-07-10T22:00:00",
      "helpersNeeded": 5,
      "meetingPoint": "Infostand",
      "imageUrl": null
    }
  ]
}
```

Fouten: 400, 401, 403, 503.

## Images

### POST /images → 201

Stuur het bestand als `multipart/form-data` met de naam `file`. Alleen JPEG en PNG, maximaal 5 MB.

```json
{ "imageUrl": "/images/3f0e6a52-8f0b-4d57-9a53-6a4c1f1f7c10" }
```

Zet dit pad daarna in `imageUrl` van een project, shift of profiel.

Fouten: 400 (geen bestand, te groot of geen JPEG/PNG), 401.

### GET /images/{id} → 200

Geeft de foto zelf terug, geen JSON. Fouten: 404.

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
    "volunteer": {
      "email": "vrijwilliger@example.com",
      "name": "Test Vrijwilliger",
      "phone": "0470 00 00 00",
      "imageUrl": null
    },
    "motivation": "Ik heb al vaker achter de bar gestaan",
    "status": "PENDING",
    "createdAt": "2027-05-02T14:30:00"
  }
]
```

De naam en tijden van het project en de shift worden bij het kandidaat stellen gekopieerd, want die wijzigen niet meer. De gegevens in `volunteer` komen telkens uit de user-service, want een profiel kan wel wijzigen.

Fouten: 401, 404 (nog geen profiel).

### POST /registrations → 201

`motivation` is niet verplicht.

```json
{
  "eventId": "675f0c2e8f8e4a0c9b7e2f6a",
  "shiftId": "b7d1c1de-52a4-4a55-9d0e-0d5c1c2f8a11",
  "motivation": "Ik heb al vaker achter de bar gestaan"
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
  "email": "vrijwilliger@example.com",
  "name": "Test Vrijwilliger",
  "phone": "0470 00 00 00",
  "imageUrl": "/images/9c1b7d0e-2b1f-4a7e-8f3c-5d2e6b7a8c90",
  "role": "VOLUNTEER"
}
```

`role` is `VOLUNTEER` of `ORGANIZER`. Fouten: 401, 404 (nog geen profiel; de app toont dan het profielscherm en roept `POST /users` op).

### POST /users → 201

Het e-mailadres komt uit de header en de rol is altijd `VOLUNTEER`. Stuur die dus niet mee. Alleen `name` is verplicht.

```json
{
  "name": "Test Vrijwilliger",
  "phone": "0470 00 00 00",
  "imageUrl": null
}
```

Antwoord: het profiel, in dezelfde vorm als hierboven.

Fouten: 400, 401, 409.

### PUT /users/me → 200

Zelfde body als `POST /users`. Stuur alle velden mee: een veld dat je weglaat, wordt leeg. E-mailadres en rol kan je niet wijzigen.

Antwoord: het aangepaste profiel.

Fouten: 400, 401, 404.
