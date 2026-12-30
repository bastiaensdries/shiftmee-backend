# ShiftMee: waar staan we?

23 december 2026, van Dries

**Kort:** de backend is klaar en je logt nu in met Google. Jij speelt de vrijwilliger, ik de organisator.

## Wat is er veranderd?

Vroeger zei je zelf wie je was, met `X-User-Email`. Iedereen kon zich dus als iemand anders voordoen. Dat werkt niet meer.

Nu log je in bij Google en krijg je een token: een bewijs van wie je bent, ongeveer een uur geldig. Onze gateway, de voordeur van de backend, controleert dat bij elk verzoek. Projecten en foto's bekijken kan nog zonder login. Stuur je meer dan 100 verzoeken per minuut, dan moet je even wachten.

## Jij bent de vrijwilliger

Je logt in met je eigen Google-account, maakt een profiel en stelt je kandidaat voor een shift. Ik keur je goed. Zo tonen we op de demo allebei de rollen. Een nieuw profiel is vanzelf vrijwilliger, dus je hoeft niets in te stellen.

## Wat moet je doen?

1. Stuur me je Gmail-adres, dan voeg ik je toe als testgebruiker.
2. Doe `git pull` in shiftmee-backend en start alles zoals in de [README](../README.md#starten) staat.
3. Importeer de Postman-collectie die ik je stuur. Log in bij de map "2. Vrijwilliger" en kies daar **ID token**. De Client Secret krijg je apart van mij, zet die nooit op GitHub.

**Hierna:** de app. Die is nog leeg en moet straks hetzelfde token meesturen.
