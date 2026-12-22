# Hoe we AI gebruiken

Eén regel per taak, voor beide repo's. Schrijf ook op wat niet werkte; dat maakt de beschrijving geloofwaardig en nuttig.

| Datum | Wie | Tool | Waarvoor | Wat we zelf beslisten of aanpasten |
|---|---|---|---|---|
| 2026-12-22 | Dries | Claude | concept, scope en eerste versie van deze documenten | vrijwilligersportaal, meerdere projecten, kandidaat per shift, app eenvoudig houden |
| 2026-12-22 | Dries | Claude | klassendiagram en uitbreiding van de API | foto's bij project, shift en gebruiker, meer velden |
| 2026-12-22 | Dries | Claude | werkwijze voor AI-tools, teststrategie en architectuurregels | Claude Code en OpenCode naast elkaar, maximaal unit tests, strikte lagen |
| 2026-12-22 | Dries | Claude | taak 01: projectstructuur, architectuurtests en automatische controle | poort 3308 omdat 3306 bezet was, geen `client` in de user-service, dekking enkel met unit tests; Spotless eiste eerst CRLF op Windows, dat is aangepast; OpenCode vond een gat in architectuurregel 2 dat Claude gemist had; de controle op GitHub vond een versie die niet op Java 17 werkt |
| 2026-12-22 | Dries | OpenCode en Claude Code | taak 02: user-service; OpenCode deed stap 1 en 2, Claude Code stap 3 tot 7 | plan eerst laten nakijken; fouten buiten de taak (onbekend pad, te lange telefoon) laten we aan Spring over; stap 6 was voor OpenCode bedoeld maar kwam bij Claude Code terecht |
| 2026-12-22 | Dries | OpenCode, Claude Code en Claude | taak 03: event-service; OpenCode deed stap 1 tot 3, Claude Code stap 4 tot 7, Claude in de chat schreef de taak uit en keek elke stap na | geen controle op een lege shift en geen time-out, om het eenvoudig te houden; Claude Code moest zijn uitleg over een weggelaten `helpersNeeded` na een test rechtzetten |
| 2026-12-22 | Dries | Claude Code en Claude | taak 04: foto's in de event-service; Claude in de chat schreef de taak uit, Claude Code voerde ze uit | de foto van Buurtloop blijft PNG in plaats van JPEG, want Claude Code zag dat het bestand niet klopte met de taak; geen controle op de inhoud van het bestand; Claude Code testte uploads boven 5 MB met curl, Node en Python en besloot dat een extra Tomcat-instelling niet nodig was; ze was toch nodig, dat bleek pas bij een test in de browser |
| 2026-12-22 | Dries | Claude Code en Claude | taak 05: api-gateway; Claude in de chat schreef de taak uit, Claude Code voerde ze uit | routes enkel in `application.yml`, elk met exact pad en methode, zodat de endpoints tussen services niet van buiten bereikbaar zijn; na de fout in taak 04 zijn grote uploads via de gateway meteen in Chrome geprobeerd |
| 2026-12-22 | Dries | Claude Code en Claude | taak 06: registration-service; Claude in de chat schreef de taak uit, Claude Code voerde ze uit in vier delen | een organisator mag van gedacht veranderen; geen vergrendeling als twee organisatoren tegelijk goedkeuren; het volledige scenario is ook met alle echte services via de gateway doorlopen |
