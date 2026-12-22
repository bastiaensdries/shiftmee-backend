# Samenwerken

Geldt voor beide repo's.

## Werkwijze

1. Kies een issue en zet jezelf erop.
2. Haal de laatste versie op: `git switch main`, dan `git pull`.
3. Maak een branch: `git switch -c feature/event-service`.
4. Werk met één AI-sessie per issue.
5. Voer de tests uit.
6. Push de branch en open een pull request.
7. De ander leest de code en stelt er minstens één vraag over.
8. Pas na akkoord en groene tests voegen we samen (**Squash and merge**). Verwijder daarna de branch.

## Regels

- `main` werkt altijd. Niemand pusht er rechtstreeks naar.
- Voeg niets samen dat je niet zelf kan uitleggen.
- De API wijzigt alleen in overleg: eerst `docs/api.md` en `docs/class-diagram.md` in shiftmee-backend, daarna de code.
- Hou branches klein, hooguit een paar dagen werk.
- Geen wachtwoorden of sleutels in de repo of in een prompt.

## Commits

Kort en in het Engels, met een voorvoegsel: `feat:`, `fix:`, `test:`, `docs:` of `chore:`.

Voorbeeld: `feat: add endpoint to create events`
