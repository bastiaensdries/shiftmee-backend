# ShiftMee – backend

ShiftMee is een portaal voor vrijwilligers. Een organisator maakt een project (een evenement) met shiften. Vrijwilligers stellen zich kandidaat voor een shift en de organisator keurt ze goed of weigert ze.

> **Status:** in opbouw. De afspraken liggen vast, de code volgt.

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

## Documentatie

- [docs/scope.md](docs/scope.md): wat we bouwen en wat niet
- [docs/api.md](docs/api.md): endpoints en JSON
- [docs/class-diagram.md](docs/class-diagram.md): alle klassen en velden
- [docs/testen.md](docs/testen.md): wat we testen en welke regels automatisch gecontroleerd worden
- [docs/planning.md](docs/planning.md): taken en volgorde
- [docs/ai-gebruik.md](docs/ai-gebruik.md): hoe we AI gebruiken
- [CONTRIBUTING.md](CONTRIBUTING.md): hoe we samenwerken
- [AGENTS.md](AGENTS.md): afspraken voor AI-tools
