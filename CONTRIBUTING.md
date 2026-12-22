# Samenwerken

Geldt voor beide repo's.

## Werkwijze

We gebruiken GitHub Flow: één `main` die altijd werkt, en een korte branch per taak. Een aparte `develop`-branch hebben we met twee mensen niet nodig.

Met Claude Code doet `/start-taak` stap 2 en 3 voor jou.

1. Kies een issue en zet jezelf erop.
2. Haal de laatste versie op: `git switch main`, dan `git pull`.
3. Maak een branch: `git switch -c feature/event-service`.
4. Werk met één AI-sessie per issue. Stop je halverwege of wissel je van tool? Gebruik `/handover`.
5. Voer `./mvnw verify` uit (backend) of `flutter analyze` en `flutter test` (app).
6. Push de branch en open een pull request.
7. GitHub controleert de code automatisch. Is de controle groen? Voeg dan zelf samen (**Squash and merge**) en verwijder de branch. Wachten op de ander hoeft niet.
8. De ander bekijkt de pull request achteraf, wanneer het past, en stelt er minstens één vraag over.

## Regels

- `main` werkt altijd. Niemand pusht er rechtstreeks naar.
- Voeg niets samen dat je niet zelf kan uitleggen.
- Uitzondering: de API wijzigt alleen in overleg, want de ander bouwt erop verder. Stuur een bericht en wacht op antwoord. Pas eerst `docs/api.md` en `docs/class-diagram.md` in shiftmee-backend aan, daarna de code.
- Hou branches klein, hooguit een paar dagen werk.
- Geen wachtwoorden of sleutels in de repo of in een prompt.

## Eén keer instellen op GitHub

In beide repo's, via **Settings → Rules → Rulesets → New branch ruleset**, voor de branch `main`:

- **Restrict deletions** en **Block force pushes**
- **Require a pull request before merging**, met **Required approvals** op 0
- **Require status checks to pass**, zodra de controle één keer gedraaid heeft

Dit is de echte beveiliging van `main`. Ze geldt voor iedereen en voor elke AI-tool.

## Commits

Kort en in het Engels, met een voorvoegsel: `feat:`, `fix:`, `test:`, `docs:` of `chore:`.

Voorbeeld: `feat: add endpoint to create events`
