# Samenwerken

Geldt voor beide repo's.

## Werkwijze

1. Kies een issue en zet jezelf erop.
2. Haal de laatste versie op: `git switch main`, dan `git pull`.
3. Maak een branch: `git switch -c feature/event-service`.
4. Werk met één AI-sessie per issue.
5. Voer de tests uit.
6. Push de branch en open een pull request.
7. Zijn de tests groen? Voeg dan zelf samen (**Squash and merge**) en verwijder de branch. Wachten op de ander hoeft niet.
8. De ander bekijkt de pull request achteraf, wanneer het past, en stelt er minstens één vraag over.

## Regels

- `main` werkt altijd. Niemand pusht er rechtstreeks naar.
- Voeg niets samen dat je niet zelf kan uitleggen.
- Uitzondering: de API wijzigt alleen in overleg, want de ander bouwt erop verder. Stuur een bericht en wacht op antwoord. Pas eerst `docs/api.md` en `docs/class-diagram.md` in shiftmee-backend aan, daarna de code.
- Hou branches klein, hooguit een paar dagen werk.
- Geen wachtwoorden of sleutels in de repo of in een prompt.

## Commits

Kort en in het Engels, met een voorvoegsel: `feat:`, `fix:`, `test:`, `docs:` of `chore:`.

Voorbeeld: `feat: add endpoint to create events`
