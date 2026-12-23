# Taak 08: Agent Readiness en README

**Doel:** deze repo haalt niveau 3 in `@kodus/agent-readiness` (de opdracht vraagt minstens niveau 2), en de README bevat alles wat de opdracht vraagt.

**Branch:** `chore/agent-readiness`

Nu haalt de repo niveau 1. Eén punt houdt niveau 2 tegen: er is geen lock file. De tool herkent geen enkele lock file van Maven, wel `package-lock.json`. We gebruiken npm daarom enkel voor hulpmiddelen van ontwikkelaars, niet voor de services. Deze opzet is op een kopie uitgeprobeerd en geeft niveau 3.

## Wat er komt

| Bestand | Inhoud |
|---|---|
| `package.json` en `package-lock.json` | `private`, met als `devDependencies` `lefthook` en `@kodus/agent-readiness`. Scripts: `readiness` (`agent-readiness --no-web .`) en `prepare` (`lefthook install`) |
| `lefthook.yml` | controleert vóór elke commit de opmaak met Spotless, enkel als er Java-bestanden in de commit zitten. Moet ook op Windows werken |
| `.gitignore` | `node_modules/` |
| `.java-version` | `17`. Gebruik dit bestand ook in `controle.yml`, met `java-version-file` |
| `.github/CODEOWNERS` | `* @bastiaensdries` |
| `.github/dependabot.yml` | Maven, npm, Docker en GitHub Actions, maandelijks, met weinig open pull requests tegelijk |
| `SECURITY.md` | kort: hoe je een probleem meldt, dat geheimen nooit in de repo staan, en dat `X-User-Email` pas veilig is met OAuth2 |

In `.github/workflows/controle.yml`:

- een aparte, snelle stap vóór de tests: `mvn checkstyle:check spotless:check --batch-mode`
- de bestaande stap heet voortaan "Bouwen en testen (mvn verify)"
- de namen van de jobs `controle` en `publiceren` wijzigen niet, en `publiceren` blijft zoals het is

In `README.md`:

- de status bijwerken: de basis van de backend werkt
- een deel "Uitbreidingen": welke uitbreidingen uit de opdracht klaar zijn en welke nog komen, volgens `docs/planning.md`
- een kort deel "Testen", met een verwijzing naar `docs/testen.md`
- onder "Starten": `npm install` is optioneel en zet enkel de controle vóór elke commit aan

In `docs/ai-gebruik.md`:

- de regel over taak 07 verbeteren. Claude Code stopte niet zomaar halverwege: zijn veiligheidscontrole blokkeerde de wijziging aan de workflow, tot de student de opdracht uitdrukkelijk opnieuw gaf.
- één regel voor taak 08

## Niet doen

- De grens of de regels van de tool niet aanpassen, en geen lege bestanden maken om punten te halen.
- Geen wijzigingen aan Java-code of `pom.xml`.

## Klaar als

- [ ] `npm run readiness` toont niveau 3
- [ ] Een commit met slecht opgemaakte Java-code wordt tegengehouden, ook op Windows
- [ ] De controle op GitHub is groen
