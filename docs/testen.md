# Testen en controle

We willen fouten vinden voor ze in `main` komen. Dat gebeurt op drie momenten:

| Moment | Commando | Docker nodig? | Wat |
|---|---|---|---|
| tijdens het werken | `./mvnw test` | nee | unit tests en architectuurregels |
| voor je pusht | `./mvnw verify` | ja, Docker Desktop | alles, ook integratietests, stijl en dekking |
| bij elke pull request | automatisch, via GitHub Actions | nee, GitHub heeft Docker al | hetzelfde als `./mvnw verify` |

In PowerShell schrijf je `.\mvnw.cmd` in plaats van `./mvnw`.

Je hebt dus **geen eigen containers nodig** om code automatisch te controleren. De containers van onze services bouwen, komt er in fase 4 als extra stap bij.

## Werkwijze

Schrijf eerst de test, zie ze falen, en schrijf dan de code. Een test die nooit gefaald heeft, bewijst weinig.

## Wat testen we per laag?

| Laag | Soort | Hoe | Wat zeker |
|---|---|---|---|
| `service.impl` | unit | Mockito voor repository, client en andere services; de echte mapper | elke methode, elke regel uit `scope.md` en elke fout uit `api.md` |
| `mapper` | unit | geen mocks | elk veld, ook lege (`null`) velden |
| `controller` | unit | `@WebMvcTest` met een nagemaakte service | statuscode, JSON, ongeldige invoer (400), ontbrekende `X-User-Email` (401) |
| `client` | unit | `WebClient` met een nagemaakte `ExchangeFunction` | juiste URL, header wordt doorgestuurd, gedrag bij 404 |
| `repository` | integratie | `@DataJpaTest` of `@DataMongoTest` met Testcontainers | enkel methodes die we zelf toevoegden |
| hele service | integratie | `@SpringBootTest` met Testcontainers | start op, en één volledige weg van verzoek tot databank |
| structuur | unit | ArchUnit | de regels hieronder |

Unit tests eindigen op `Test`, integratietests op `IT`. Elke test volgt Arrange, Act, Assert en heeft een naam die zegt wat er moet gebeuren, bijvoorbeeld `updateStatus_shiftIsFull_throwsConflict`.

## Architectuurregels

ArchUnit controleert deze regels bij elke test. Breekt iemand of een AI een regel, dan faalt de build.

1. Een controller gebruikt enkel service-interfaces en DTO's. Geen repository, client, mapper, `service.impl` of entiteit. Een enum uit `model` mag wel.
2. In `service` staan enkel interfaces. De uitwerking staat in `service.impl`, eindigt op `ServiceImpl` en implementeert zo'n interface. Omgekeerd staat elke klasse die zo'n interface implementeert of op `ServiceImpl` eindigt, in `service.impl`.
3. Een repository wordt enkel gebruikt door `service.impl` en `config` (voor de voorbeelddata).
4. Een client en een mapper worden enkel gebruikt door `service.impl`.
5. Een mapper gebruikt geen repository, client of service.
6. Een DTO bevat geen entiteit of document. Een enum uit `model` mag wel.
7. Entiteiten en documenten staan enkel in `model`.
8. Geen `@Autowired` op een veld. Injectie gebeurt via de constructor.
9. Klassen eindigen op wat ze zijn: `Controller`, `Repository`, `Client`, `Mapper`. Omgekeerd staat een klasse met zo'n naam ook in het juiste package.

## Dekking

De build faalt als `service.impl` en `mapper` samen onder **90 %** van de regels of **80 %** van de vertakkingen zakken (JaCoCo). Enkel unit tests (`*Test`) tellen mee, integratietests (`*IT`) niet.

Dat is een ondergrens, geen doel. Een hoog percentage bewijst alleen dat code uitgevoerd is, niet dat het resultaat gecontroleerd is. Kijk in een review dus naar de asserts. Schrijf geen tests voor getters, setters of code van Spring zelf.
