# Taak 09: Google-login en rate limiting op de gateway

**Doel:** de gateway controleert zelf wie je bent met een token van Google, en laat per persoon een beperkt aantal verzoeken toe. Uitbreidingen 2.1 en 2.5 van de opdracht.

**Branch:** `feature/oauth2`

Lees `docs/api.md` (deel "Wie is de gebruiker?"), `docs/class-diagram.md` (deel 8) en `docs/testen.md`. In Google Cloud is alles klaar: project `shiftmee` met een OAuth-client van het type Web application.

## Kort uitgelegd

- **id_token:** een bewijs van Google met je e-mailadres erin, ondertekend en ongeveer een uur geldig. De app of Postman haalt het op en stuurt het mee als `Authorization: Bearer <id_token>`.
- **Resource server:** de gateway logt zelf niemand in. Ze controleert enkel of het token echt is. Daarom heeft ze geen Client secret nodig.
- **Rate limiting:** elke gebruiker krijgt een emmer met 100 beurten. Elk verzoek kost er één. Na een minuut is de emmer weer vol.

## Beslist voor deze taak

**Toegang**

| Endpoint | Zonder token |
|---|---|
| `GET /events` en `GET /images/**` | open |
| al de rest, ook een pad dat niet bestaat | 401 met `{ "message": "Not logged in" }` |

- Een ongeldig token geeft altijd 401 met dezelfde tekst, ook op een open endpoint.
- Een token is enkel geldig als de handtekening, de uitgever (`https://accounts.google.com`), de vervaldatum én de Client ID (`aud`) kloppen.
- CSRF staat uit. We gebruiken geen cookies, en anders geeft een `POST` zonder token 403 in plaats van 401.

**Instellingen**

- `spring.security.oauth2.resourceserver.jwt` in `application.yml`, met `issuer-uri: https://accounts.google.com`, `jwk-set-uri: https://www.googleapis.com/oauth2/v3/certs` en `audiences`.
- `audiences` komt uit `GOOGLE_CLIENT_ID`. De standaardwaarde is onze echte Client ID. Die is niet geheim, en zo start alles zonder `.env`:

```
1035240922098-qopb97hq9j3ni42t2gdos5dsbhhcib1o.apps.googleusercontent.com
```

- Het blok `client.registration` uit de slides nemen we niet over: dat is voor een gateway die zelf inlogt.

**Klassen** in `fact.it.apigateway`

| Klasse | Package | Taak |
|---|---|---|
| `SecurityConfig` | `config` | welke endpoints open zijn, tokencontrole, 401 in onze vorm |
| `UserEmailFilter` | `filter` | `GlobalFilter`: verwijdert altijd een meegestuurde `X-User-Email` en vult ze in met `email` uit het token, enkel als `email_verified` waar is |
| `RateLimitFilter` | `filter` | `GlobalFilter`, na `UserEmailFilter`: telt de verzoeken en geeft 429 als het er te veel zijn |
| `ErrorResponseWriter` | `exception` | schrijft `{ "message": "..." }` met de juiste statuscode, voor 401 en 429 |

Let op in `UserEmailFilter`: bepaal eerst het aangepaste verzoek en roep `chain.filter` maar op één plaats aan. `chain.filter` geeft altijd een lege `Mono` terug, dus met `switchIfEmpty` erachter vertrekt het verzoek twee keer.

**Rate limiting**

- 100 verzoeken per minuut. Daarboven 429 met `{ "message": "Too many requests" }`.
- Per e-mailadres: de `X-User-Email` die `UserEmailFilter` net invulde. Zonder login per IP-adres van de verbinding. Gebruik nooit `X-Forwarded-For`, want die kiest de afzender zelf.
- Bucket4j met `refillIntervally`: na een minuut in één keer weer vol. Zo krijgt het 101e verzoek zeker 429, ook tijdens de demo.
- De emmers staan in het geheugen, in een Caffeine-cache die ze na 2 minuten zonder verzoeken opruimt. Geen Redis: we draaien één gateway.
- Het aantal staat in `application.yml` als `ratelimit.requests-per-minute: 100`, zodat een unit test een lagere grens kan meegeven.
- De ingebouwde `RequestRateLimiter` gebruiken we niet: die stuurt bij 429 geen `message` mee.

**Dependencies**, enkel in de api-gateway

- `spring-boot-starter-security-oauth2-resource-server`
- `com.bucket4j:bucket4j_jdk17-core`, versie 8.23.0, beheerd in de root-`pom.xml` zoals ArchUnit
- `com.github.ben-manes.caffeine:caffeine`, zonder versie: Spring Boot beheert die

## Tests

Geen enkele test spreekt Google aan. `ApiGatewayApplicationIT` maakt zelf een RSA-sleutel, zet de publieke sleutel op een nagemaakte `HttpServer` en ondertekent eigen tokens met Nimbus, dat met de starter meekomt. `@DynamicPropertySource` vervangt enkel `jwk-set-uri` en `GOOGLE_CLIENT_ID`; de uitgever blijft die van Google. Er komt geen testprofiel of andere omweg in de code zelf.

**`ApiGatewayApplicationIT`**

1. Alle 10 endpoints, met een geldig token én een valse `X-User-Email`: het verzoek komt één keer aan, bij de juiste service, met het adres uit het token.
2. `GET /events` en `GET /images/1` zonder token, met een valse `X-User-Email`: 200, en de service krijgt geen `X-User-Email`.
3. De 8 andere endpoints zonder token: 401 met `Not logged in`, en geen enkele service wordt bereikt. De `POST`-endpoints bewijzen dat CSRF uit staat.
4. Token met een verkeerde handtekening, uitgever of Client ID, of vervallen (ruim: Spring laat 60 seconden speling): 401, en geen enkele service wordt bereikt.
5. Token met een onbevestigd e-mailadres: de service krijgt geen `X-User-Email`.
6. De drie bestaande onbekende paden: 404 met een token, 401 zonder.
7. Met een eigen e-mailadres 101 verzoeken: de eerste 100 lukken, het 101e geeft 429 met `Too many requests` en bereikt de service niet. Een ander e-mailadres kan daarna nog gewoon verder.

De bestaande tests sturen `X-User-Email` zelf mee. Dat mag nu niet meer werken, dus die aanpassing is terecht.

**Unit tests:** `UserEmailFilterTest` en `RateLimitFilterTest`, met een nagemaakte `GatewayFilterChain`. Bij de tweede ook: zonder login telt het IP-adres.

## Andere bestanden

| Bestand | Wijziging |
|---|---|
| `docker-compose.yml` | `GOOGLE_CLIENT_ID: ${GOOGLE_CLIENT_ID:-<onze Client ID>}` bij de api-gateway |
| `.env.example` | `GOOGLE_CLIENT_ID` onder de kop van de api-gateway |
| `docs/api.md` | code 429, `Too many requests`: meer dan 100 verzoeken per minuut. In "Wie is de gebruiker?" enkel nog de werkwijze met het token. Vermeld dat een ongeldig of vervallen token ook op een open endpoint 401 geeft |
| `docs/class-diagram.md` | deel 8: de vier klassen hierboven |
| `docs/planning.md` | zie hieronder |
| `README.md` | 2.1 en 2.5 op "klaar". Pas ook de twee zinnen aan die zeggen dat er nog geen uitbreiding klaar is: in "Status" bovenaan en in "Uitbreidingen". Zet Google in het schema en voeg een kort deel "Inloggen met Postman" toe (zie hieronder) |
| `SECURITY.md` | de bekende beperking is opgelost. Wat blijft: de services vertrouwen de header, dus enkel de gateway mag van buiten bereikbaar zijn |
| `docs/ai-gebruik.md` | één regel |

**`docs/planning.md`**

- Fase 5: OAuth2 op de gateway en rate limiting zijn klaar. Google-login in de app wordt een apart punt, nog open.
- Fase 4: "README afwerken" is klaar.
- Fase 4: splits "Agent Readiness minstens L2" in twee punten: de backend is klaar en haalt niveau 3, de app is nog open.
- "Verder werken": vervang het stuk over zelf een `X-User-Email` kiezen door inloggen met Google, met een verwijzing naar de README.

**Inloggen met Postman:** Authorization > OAuth 2.0, met Authorize using browser aangevinkt.

| Veld | Waarde |
|---|---|
| Auth URL | `https://accounts.google.com/o/oauth2/v2/auth?prompt=select_account` |
| Access Token URL | `https://oauth2.googleapis.com/token` |
| Client ID | de waarde hierboven |
| Client Secret | vraag ze aan Dries, zet ze nooit in de repo |
| Scope | `openid profile email` |
| Use Token Type | ID token |

Vermeld er ook bij dat je de eerste organisator kiest met `ORGANIZER_EMAIL` in `.env`, vóór dat adres een profiel maakt.

## Stappen (Claude Code)

Alles in één keer, met drie commits na de commit van dit bestand. Voer vóór elke commit met Java-code `./mvnw spotless:apply` uit. Lefthook controleert daarna de opmaak, waardoor zo'n commit 20 tot 30 seconden langer duurt: wacht dat af en sla de controle nooit over met `--no-verify`.

1. **Login:** tests, `SecurityConfig`, `UserEmailFilter`, `ErrorResponseWriter`, instellingen
2. **Rate limiting:** tests en `RateLimitFilter`
3. **Documentatie:** de tabel hierboven
4. **Controleren:** `./mvnw verify`. Bouw daarna alles in Docker onder de projectnaam `shiftmee-test`. Controleer met `curl`: `GET /events` en een foto geven 200, `GET /users/me` met enkel een zelfgekozen `X-User-Email` geeft 401, en een onzin-token geeft 401. Ruim enkel `shiftmee-test` op, met zijn volumes. Is een poort bezet door de containers van de student, vraag dan eerst of ze even mogen stoppen.

## Niet doen

- Geen wijzigingen aan de event-, registration- en user-service.
- Geen Client secret, token of echt e-mailadres in een bestand.
- Geen Redis, CORS, Kubernetes of Google-login in de app: dat is niet voor deze taak.
- Geen instelling of profiel dat de login uitschakelt.

## Klaar als

- [ ] `./mvnw verify` slaagt en de controle op GitHub is groen
- [x] Beide studenten zijn akkoord met de wijzigingen aan `docs/api.md` en `docs/class-diagram.md`
- [ ] De student doorloopt met Postman en twee Google-accounts: profiel maken als vrijwilliger, kandidaat stellen, en goedkeuren als organisator
- [ ] 101 snelle verzoeken in Postman eindigen met 429
