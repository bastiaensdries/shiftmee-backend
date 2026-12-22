# Hoe we AI gebruiken

Eén regel per taak, voor beide repo's. Schrijf ook op wat niet werkte; dat maakt de beschrijving geloofwaardig en nuttig.

| Datum | Wie | Tool | Waarvoor | Wat we zelf beslisten of aanpasten |
|---|---|---|---|---|
| 2026-12-22 | Dries | Claude | concept, scope en eerste versie van deze documenten | vrijwilligersportaal, meerdere projecten, kandidaat per shift, app eenvoudig houden |
| 2026-12-22 | Dries | Claude | klassendiagram en uitbreiding van de API | foto's bij project, shift en gebruiker, meer velden |
| 2026-12-22 | Dries | Claude | werkwijze voor AI-tools, teststrategie en architectuurregels | Claude Code en OpenCode naast elkaar, maximaal unit tests, strikte lagen |
| 2026-12-22 | Dries | Claude | taak 01: projectstructuur, architectuurtests en automatische controle | poort 3308 omdat 3306 bezet was, geen `client` in de user-service, dekking enkel met unit tests; Spotless eiste eerst CRLF op Windows, dat is aangepast; OpenCode vond een gat in architectuurregel 2 dat Claude gemist had; de controle op GitHub vond een versie die niet op Java 17 werkt |
