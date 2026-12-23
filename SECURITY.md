# Beveiliging

ShiftMee is een schoolproject. Enkel de laatste versie op `main` wordt onderhouden.

## Een probleem melden

Open een issue met enkel de vraag om contact, zonder details over het lek: deze repo is openbaar. We spreken dan af hoe je de details privé doorgeeft.

## Geheimen

Wachtwoorden, sleutels en `.env` staan nooit in de repo. Ze komen uit omgevingsvariabelen, en op GitHub uit de secrets van de repo. Enige uitzondering: `localdev`, het wachtwoord voor databanken op je eigen computer.

Staat er toch een geheim in een commit? Maak het meteen ongeldig en kies een nieuw. Verwijderen uit de code volstaat niet, want het blijft in de geschiedenis staan.

## Bekende beperking: `X-User-Email`

De services herkennen de gebruiker aan de header `X-User-Email`. Zolang OAuth2 er niet is, kiest de afzender die zelf en kan iedereen zich dus als iemand anders voordoen. Gebruik deze versie daarom enkel voor ontwikkeling, met testadressen.

De header is pas veilig met OAuth2: dan controleert de gateway het token, verwijdert ze een meegestuurde `X-User-Email` en vult ze die zelf in. Zie [docs/api.md](docs/api.md).
