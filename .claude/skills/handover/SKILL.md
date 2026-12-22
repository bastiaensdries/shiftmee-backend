---
name: handover
description: Draag lopend werk in ShiftMee over aan een volgende sessie, een andere AI-tool of de andere student. Gebruik dit alleen als de student er zelf om vraagt.
---

# Werk overdragen

De volgende lezer kent dit gesprek niet. Schrijf dus alles op wat nodig is om verder te werken, en niets meer.

1. Voer `git status` en de snelle tests uit (zie "Testen" in `AGENTS.md`), zodat je de echte toestand beschrijft.
2. Schrijf `docs/handover/<taak>.md`. `<taak>` is de naam van de branch zonder het deel voor de `/`. Vervang een bestaand bestand. Hou het onder één pagina:

```
# Overdracht: <taak>

Taak: <issue of bestand>
Branch: <naam>
Datum: <datum>

## Klaar
## Nog te doen
De eerste stap is concreet: bestand, klasse of test.
## Keuzes
Wat beslist is en waarom. Ook wat we geprobeerd hebben en niet werkte.
## Toestand van de tests
Wat slaagt, wat faalt en waarom.
## Open vragen
```

3. Schrijf er geen wachtwoorden, sleutels of tokens in.
4. Toon het bestand aan de student en vraag of het klopt.
5. Commit alles met `chore: handover <taak>` en vraag of je mag pushen. Zonder push ziet de andere student het niet.

Verder werken doe je met `start-taak` en dezelfde taak.
