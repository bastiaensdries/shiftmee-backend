# Beveiliging

ShiftMee is een schoolproject. Enkel de laatste versie op `main` wordt onderhouden.

## Een probleem melden

Open een issue met enkel de vraag om contact, zonder details over het lek: deze repo is openbaar. We spreken dan af hoe je de details privé doorgeeft.

## Geheimen

Wachtwoorden, sleutels en `.env` staan nooit in de repo. Ze komen uit omgevingsvariabelen, en op GitHub uit de secrets van de repo. Enige uitzondering: `localdev`, het wachtwoord voor databanken op je eigen computer.

In Kubernetes staat `localdev` in `k8s/01-mysql-secret.yaml`. Het e-mailadres van de organisator staat er niet bij: dat Secret maak je met een commando uit `.env`, zie [README.md](README.md#starten-met-kubernetes).

Staat er toch een geheim in een commit? Maak het meteen ongeldig en kies een nieuw. Verwijderen uit de code volstaat niet, want het blijft in de geschiedenis staan.

## Wie is de gebruiker?

De gateway controleert het token van Google, verwijdert een meegestuurde `X-User-Email` en vult die zelf in. Je kan je via de gateway dus niet als iemand anders voordoen. Zie [docs/api.md](docs/api.md).

De services zelf vertrouwen de header `X-User-Email` en controleren geen token. Daarom mag enkel de gateway van buiten bereikbaar zijn: geef de services in `docker-compose.yml` nooit `ports`, en gebruik in `k8s/` enkel voor de gateway `NodePort`. Al de rest blijft `ClusterIP`.
