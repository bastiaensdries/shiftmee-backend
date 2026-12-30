# ShiftMee – backend

ShiftMee is een portaal voor vrijwilligers. Een organisator maakt een project (een evenement) met shiften. Vrijwilligers stellen zich kandidaat voor een shift en de organisator keurt ze goed of weigert ze.

> **Status:** de basis van de backend werkt. Alle endpoints uit [docs/api.md](docs/api.md) zijn klaar, getest en bereikbaar via de gateway. Inloggen met Google, rate limiting en Kubernetes zijn klaar, de andere uitbreidingen volgen.

Deze repo bevat de microservices en de API Gateway. De Flutter-app zit in [shiftmee-app](https://github.com/bastiaensdries/shiftmee-app).

## Componenten

| Component | Poort | Databank | Taak |
|---|---|---|---|
| api-gateway | 8083 | – | enige toegang voor de app |
| event-service | 8080 | MongoDB | projecten, hun shiften en alle foto's |
| registration-service | 8081 | MySQL | kandidaturen |
| user-service | 8082 | MySQL | profielen en rollen |

```mermaid
flowchart TD
    app[Flutter-app] --> gw[api-gateway :8083]
    app -->|inloggen| google[Google]
    gw -->|is dit token echt?| google
    gw --> ev[event-service :8080]
    gw --> reg[registration-service :8081]
    gw --> us[user-service :8082]
    reg -->|bestaat de shift?| ev
    reg -->|wie is dit?| us
    ev -->|is dit een organisator?| us
    ev --> mongo[(MongoDB)]
    reg --> mysql1[(MySQL registrations)]
    us --> mysql2[(MySQL users)]
```

## Starten

Je hebt Docker Desktop en Java 17 of hoger nodig. In PowerShell:

```powershell
.\mvnw.cmd package -DskipTests
docker compose up -d --build
```

Na ongeveer een minuut staan de projecten op <http://localhost:8083/events>. Enkel de gateway is bereikbaar, de services niet.

| Wat | Commando |
|---|---|
| images van Docker Hub gebruiken, zonder zelf te bouwen | `docker compose pull`, dan `docker compose up -d --no-build` |
| enkel de databanken, om een service in je IDE te starten | `docker compose up -d event-db registration-db user-db` |
| logboek van een service | `docker compose logs event-service` |
| stoppen, de gegevens blijven | `docker compose stop` |
| alles verwijderen, **ook de gegevens** | `docker compose down -v` |

Een ander wachtwoord of een andere organisator? Kopieer `.env.example` naar `.env` en pas de waarden aan. Het wachtwoord moet je vóór de eerste start kiezen: een bestaande databank behoudt het oude.

Optioneel: `npm install` (met Node.js) zet enkel de controle vóór elke commit aan. Die houdt slecht opgemaakte Java-code tegen. De services zelf hebben geen npm nodig.

## Starten met Kubernetes

Kubernetes is een tweede manier om dezelfde images te starten, naast Docker Compose. Voor dagelijks werk volstaat Compose. De gegevens van de twee staan los van elkaar.

**Eén keer instellen:** zet in Docker Desktop bij **Settings > Kubernetes** de optie **Enable Kubernetes** aan en kies **kubeadm**. Met kind is de gateway niet zomaar bereikbaar op `localhost`.

Leg Compose eerst stil met `docker compose stop`, anders draait alles dubbel. Daarna in PowerShell:

```powershell
kubectl config use-context docker-desktop
kubectl apply -f k8s/00-namespace.yaml
kubectl create secret generic organizer --from-env-file=.env -n shiftmee
kubectl apply -f k8s/
kubectl get pods -n shiftmee
```

Staan alle zeven pods op `1/1`, dan vind je de projecten op <http://localhost:30083/events>. Het derde commando geeft `ORGANIZER_EMAIL` door uit `.env`. Heb je geen `.env`, sla het dan over: dan is `organisator@example.com` de organisator.

| | Docker Compose | Kubernetes |
|---|---|---|
| Postman, `baseUrl` | `http://localhost:8083` | `http://localhost:30083` |
| App in de Android-emulator | `http://10.0.2.2:8083` | `http://10.0.2.2:30083` |

De gateway is een `NodePort` en dus van buiten bereikbaar. De services en databanken zijn `ClusterIP`: enkel bereikbaar binnen Kubernetes. Wat elk bestand doet, staat in de bestanden in `k8s/` zelf.

| Wat | Commando |
|---|---|
| logboek van een service | `kubectl logs deployment/event-service -n shiftmee` |
| nieuwe images van Docker Hub gebruiken | `kubectl rollout restart deployment -n shiftmee` |
| stoppen, de gegevens blijven | `kubectl scale deployment --all --replicas=0 -n shiftmee` |
| opnieuw starten | `kubectl apply -f k8s/` |
| alles verwijderen, **ook de gegevens** | `kubectl delete namespace shiftmee` |

**Blijft `kubectl get nodes` een fout met `EOF` geven?** Voer dan `docker info --format "{{.CgroupVersion}}"` uit. Staat er `1`, dan weigert Kubernetes te starten. Zet dit in `.wslconfig` in je gebruikersmap (`C:\Users\<naam>`), voer `wsl --shutdown` uit en start Docker Desktop opnieuw:

```ini
[wsl2]
kernelCommandLine = cgroup_no_v1=all
```

## Inloggen met Postman

De projecten en foto's bekijken kan zonder login. Voor al de rest stuur je een token van Google mee. Kies in Postman **Authorization > OAuth 2.0**, vink **Authorize using browser** aan en vul in:

| Veld | Waarde |
|---|---|
| Auth URL | `https://accounts.google.com/o/oauth2/v2/auth?prompt=select_account` |
| Access Token URL | `https://oauth2.googleapis.com/token` |
| Client ID | `1035240922098-qopb97hq9j3ni42t2gdos5dsbhhcib1o.apps.googleusercontent.com` |
| Client Secret | vraag ze aan Dries, zet ze nooit in de repo |
| Scope | `openid profile email` |
| Use Token Type | ID token |

Een token is ongeveer een uur geldig. Krijg je daarna 401, haal dan een nieuw op.

De eerste organisator kies je met `ORGANIZER_EMAIL` in `.env`. Doe dat vóór dat adres een profiel maakt, want een nieuw profiel is altijd vrijwilliger.

## Testen

| Wat | Commando |
|---|---|
| snel, zonder Docker | `.\mvnw.cmd test` |
| alles, met Docker Desktop | `.\mvnw.cmd verify` |

GitHub Actions voert bij elke pull request de volledige controle uit. Wat we testen en welke regels gelden, staat in [docs/testen.md](docs/testen.md).

## Uitbreidingen

De basis van de opdracht is klaar, met een Dockerfile per service, `docker-compose.yml` en images die GitHub Actions op [Docker Hub](https://hub.docker.com/u/r1008683) publiceert. Van de uitbreidingen zijn OAuth2, rate limiting en Kubernetes klaar. De andere komen nog, een voor een:

| Uitbreiding | Nummer in de opdracht | Status |
|---|---|---|
| OAuth2 via Google op de gateway | 2.1 | klaar |
| Kubernetes-manifests | 2.2 | klaar |
| Prometheus | 2.2.1 | gepland |
| Grafana | 2.2.1.1 | gepland |
| ClusterIP en NodePort | 2.2.2 | klaar |
| Rate limiting op de gateway | 2.5 | klaar |

De volgorde staat in [docs/planning.md](docs/planning.md).

## Documentatie

- [docs/scope.md](docs/scope.md): wat we bouwen en wat niet
- [docs/api.md](docs/api.md): endpoints en JSON
- [docs/class-diagram.md](docs/class-diagram.md): alle klassen en velden
- [docs/testen.md](docs/testen.md): wat we testen en welke regels automatisch gecontroleerd worden
- [docs/planning.md](docs/planning.md): taken en volgorde
- [docs/ai-gebruik.md](docs/ai-gebruik.md): hoe we AI gebruiken
- [CONTRIBUTING.md](CONTRIBUTING.md): hoe we samenwerken
- [AGENTS.md](AGENTS.md): afspraken voor AI-tools
