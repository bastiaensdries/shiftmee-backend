# Planning

Elke taak wordt een GitHub-issue. Persoon A en B spreken we nog af.

## Fase 1 – Afspraken (samen)

- [ ] Documenten nalezen en goedkeuren
- [ ] Bescherming van `main` aanzetten: pull request verplicht, 0 goedkeuringen nodig
- [ ] Maven-structuur met vier lege projecten; `./mvnw verify` slaagt
- [ ] Flutter-project aanmaken; `flutter test` slaagt
- [ ] GitHub Actions test elke pull request, in beide repo's

## Fase 2 – Backend en app (tegelijk)

| Taak | Repo | Wie | Klaar als |
|---|---|---|---|
| event-service | backend | A | projecten opvragen en aanmaken werkt, met tests |
| foto's in de event-service | backend | A | foto uploaden en opvragen werkt, met tests |
| api-gateway | backend | A | alle 10 endpoints zijn bereikbaar via poort 8083 |
| lijst en detail | app | A | projecten en shiften zijn zichtbaar met voorbeelddata |
| user-service | backend | B | profiel opvragen, aanmaken en aanpassen werkt, met tests |
| registration-service | backend | B | kandidaat stellen en beslissen werkt, met tests |
| login, profiel en kandidaturen | app | B | de drie schermen werken met voorbeelddata en een testgebruiker |

Volgorde voor de backend: eerst user-service en event-service, dan registration-service, want die gebruikt de twee andere.

## Fase 3 – Verbinden (samen)

- [ ] De app gebruikt de gateway in plaats van voorbeelddata
- [ ] Demo: kandidaat stellen, goedkeuren, resultaat zien

## Fase 4 – Basis afwerken

- [ ] Dockerfile per service en gateway
- [ ] `docker-compose.yml` met databanken
- [ ] GitHub Actions bouwt en publiceert de containers
- [ ] Integratietests nakijken
- [ ] README afwerken
- [ ] Agent Readiness minstens L2: `npx @kodus/agent-readiness .`

## Fase 5 – Uitbreidingen (een voor een)

- [ ] OAuth2 via Google, ook in de app
- [ ] Rate limiting
- [ ] Kubernetes met ClusterIP en NodePort
- [ ] Prometheus, met screenshots
- [ ] Grafana

Bij elke uitbreiding legt degene die ze bouwde ze kort uit aan de ander.
