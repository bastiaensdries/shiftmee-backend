# Scope

**Basisprincipe:** de applicatie blijft eenvoudig. De technische uitbreidingen doen we wel, want daar leren we van.

## Begrippen

| Begrip | In de code | Betekenis |
|---|---|---|
| Project | `Event` | een evenement met een datum en locatie, bijvoorbeeld een festival |
| Shift | `Shift` | een taak met een begin- en einduur, bijvoorbeeld "Bar, 18u-22u, 5 helpers" |
| Kandidatuur | `Registration` | een vrijwilliger die zich kandidaat stelt voor één shift |
| Vrijwilliger | `VOLUNTEER` | stelt zich kandidaat |
| Organisator | `ORGANIZER` | maakt projecten en beslist over kandidaturen |

## Wat we bouwen

- Iedereen ziet de projecten met hun shiften.
- Een vrijwilliger stelt zich kandidaat voor een shift, niet voor het hele project.
- Een kandidatuur begint als `PENDING`. De organisator maakt er `APPROVED` of `REJECTED` van.
- Een vrijwilliger ziet zijn eigen kandidaturen. Een organisator ziet ze allemaal.
- Een organisator maakt een project met shiften aan.
- Een project, shift en gebruiker kunnen elk één foto hebben.
- Een gebruiker vult zijn eigen profiel in en kan het aanpassen.

Alle klassen en velden staan in [class-diagram.md](class-diagram.md).

## Regels

1. Je kan niet meer kandidaten goedkeuren dan er helpers nodig zijn.
2. Je kan je maar één keer kandidaat stellen voor dezelfde shift.
3. Een nieuwe gebruiker is altijd vrijwilliger. De eerste organisator zetten we vooraf in de databank.
4. Elke organisator beheert alle projecten.
5. Foto's zijn JPEG of PNG, maximaal 5 MB.

## Schermen in de app

1. Inloggen
2. Lijst met projecten
3. Detail van een project, met de shiften en de knop "Kandidaat stellen"
4. Kandidaturen: de vrijwilliger ziet zijn status, de organisator keurt goed of weigert
5. Profiel: naam, telefoon en foto. Verschijnt vanzelf bij de eerste login.

Een project aanmaken en er foto's aan toevoegen gebeurt voorlopig via Postman.

## Wat we niet bouwen

- tickets, bezoekers of betalingen
- projecten of shiften wijzigen of verwijderen
- een kandidatuur intrekken
- meerdere foto's per project, foto's bewerken of verwijderen
- controle op overlappende shiften
- het aantal vrije plaatsen tonen
- zoeken, filteren, meldingen of e-mails
- organisaties, teams of een eigenaar per project

## Technische uitbreidingen

| Uitbreiding | Nummer in de opdracht |
|---|---|
| OAuth2 via Google op de gateway | 2.1 |
| Kubernetes-manifests | 2.2 |
| Prometheus | 2.2.1 |
| Grafana | 2.2.1.1 |
| ClusterIP en NodePort | 2.2.2 |
| Rate limiting op de gateway | 2.5 |

Niet: een eigen auth-service (2.3) of Keycloak (2.4), want die vervangen Google.
