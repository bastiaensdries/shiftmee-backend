# Planning

Bijgewerkt op 30 december 2026. Een taak staat als bestand in `docs/taken` of als GitHub-issue. "Vrij" betekent: nog niemand is eraan begonnen. Laat het weten voor je start.

## Verder werken

**De backend werkt:** alle 10 endpoints uit [api.md](api.md) zijn klaar, getest en bereikbaar via de gateway op poort 8083. Starten staat in de [README](../README.md#starten).

**De volgende vrije taak is de app:** begin met `docs/taken/01-flutter-project.md` in shiftmee-app. Daarna de schermen hieronder.

1. Clone beide repo's naast elkaar in één map. Heb je ze al, voer dan in elke repo `git switch main` en `git pull` uit.
2. Start de backend zoals in de README. Vanuit een Android-emulator is het adres `http://10.0.2.2:8083`.
3. Typ in Claude Code, in shiftmee-app: `/start-taak docs/taken/01-flutter-project.md`

Je bent wie je bij Google bent. Hoe je inlogt met Postman, staat in de [README](../README.md#inloggen-met-postman):

- **Organisator:** zet je Google-adres als `ORGANIZER_EMAIL` in `.env`, vóór dat adres een profiel maakt.
- **Vrijwilliger:** log in met een ander Google-account en maak eerst een profiel met `POST /users`.

Bij de eerste start staan er twee projecten met een foto klaar. "Inschrijvingen" van de Buurtloop heeft maar 1 plaats: handig om `Shift is full` te tonen.

## Fase 1 – Afspraken (samen)

- [ ] Documenten nalezen en goedkeuren
- [x] Backend: bescherming van `main`
- [ ] App: bescherming van `main`, zodra taak 01 van de app klaar is
- [x] Backend: [taak 01](taken/01-projectstructuur.md), projectstructuur en automatische controle
- [ ] App: `docs/taken/01-flutter-project.md` in shiftmee-app (vrij)

## Fase 2 – Backend en app

| Taak | Repo | Wie | Klaar als |
|---|---|---|---|
| [user-service](taken/02-user-service.md) | backend | Dries, klaar | profiel opvragen, aanmaken en aanpassen werkt, met tests |
| [event-service](taken/03-event-service.md) | backend | Dries, klaar | projecten opvragen en aanmaken werkt, met tests |
| [foto's in de event-service](taken/04-fotos.md) | backend | Dries, klaar | foto uploaden en opvragen werkt, met tests |
| [api-gateway](taken/05-api-gateway.md) | backend | Dries, klaar | alle 10 endpoints zijn bereikbaar via poort 8083 |
| [registration-service](taken/06-registration-service.md) | backend | Dries, klaar | kandidaat stellen en beslissen werkt, met tests |
| lijst en detail | app | vrij | projecten en shiften zijn zichtbaar |
| login, profiel en kandidaturen | app | vrij | de drie schermen werken met een testgebruiker |

De app hoeft niet meer met voorbeelddata te werken: de echte backend is er.

## Fase 3 – Verbinden (samen)

- [ ] De app gebruikt de gateway
- [ ] Demo: kandidaat stellen, goedkeuren, resultaat zien

## Fase 4 – Basis afwerken

- [x] Dockerfile per service en gateway ([taak 07](taken/07-docker.md))
- [x] `docker-compose.yml` met alle services en databanken
- [x] GitHub Actions bouwt en publiceert de containers op [Docker Hub](https://hub.docker.com/u/r1008683)
- [ ] Integratietests nakijken
- [x] README afwerken
- [x] Backend: Agent Readiness minstens L2, de backend haalt niveau 3 ([taak 08](taken/08-agent-readiness.md))
- [ ] App: Agent Readiness minstens L2: `npx @kodus/agent-readiness .`

## Fase 5 – Uitbreidingen (een voor een)

- [x] OAuth2 via Google op de gateway ([taak 09](taken/09-oauth2.md))
- [x] Rate limiting op de gateway ([taak 09](taken/09-oauth2.md))
- [ ] Google-login in de app
- [x] Kubernetes met ClusterIP en NodePort ([taak 10](taken/10-kubernetes.md))
- [ ] Prometheus, met screenshots
- [ ] Grafana

Bij elke uitbreiding legt degene die ze bouwde ze kort uit aan de ander.

## Voor later, geen haast

- Draait een service niet, dan geeft de gateway 500 zonder onze `message`. De app moet daar tegen kunnen, en ook tegen een verbroken verbinding bij foto's boven 20 MB.
- De twee voorbeeldfoto's vervangen door neutrale beelden zonder logo, met dezelfde naam en hetzelfde type.
- De app moet bij het uploaden het type van de foto meesturen (`image/jpeg` of `image/png`).
