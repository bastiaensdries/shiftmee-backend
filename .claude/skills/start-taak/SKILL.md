---
name: start-taak
description: Start of hervat een taak in ShiftMee volgens de vaste werkwijze. Gebruik dit alleen als de student er zelf om vraagt, met een issuenummer of een bestand uit docs/taken.
argument-hint: "issuenummer of bestand uit docs/taken"
---

# Een taak starten

De student geeft een issuenummer of een bestand uit `docs/taken`. Ontbreekt dat, vraag er dan naar.

## 1. Voorbereiden

1. Voer `git status` uit. Zijn er wijzigingen die niet gecommit zijn? Stop en vraag wat ermee moet gebeuren. Gooi nooit zelf iets weg.
2. Voer `git fetch` uit en kijk of er al een branch voor deze taak bestaat.
   - **Bestaat ze?** Ga naar die branch, haal de laatste versie op en lees `docs/handover/<taak>.md` als dat er is. Je hervat de taak.
   - **Bestaat ze niet?** Ga naar `main`, voer `git pull --ff-only` uit en maak een branch: `feature/`, `fix/`, `chore/` of `docs/` met een korte Engelse naam.
3. Lees de taak. Voor een issue: `gh issue view <nummer>`. Werkt `gh` niet, vraag de student dan om de tekst te plakken.
4. Lees de documenten onder "Lees eerst" in `AGENTS.md`.

## 2. Plan

Toon een kort plan en **wacht op akkoord**. Schrijf nog geen code.

- welke bestanden je maakt of wijzigt
- welke tests je schrijft
- wat onduidelijk is, of in strijd met `AGENTS.md` of de documenten

## 3. Bouwen

Werk in kleine stappen. Per stap:

1. Schrijf eerst de test en laat zien dat ze faalt.
2. Schrijf net genoeg code om ze te doen slagen.
3. Voer de snelle tests uit (zie "Testen" in `AGENTS.md`).
4. Leg in enkele zinnen uit wat de code doet en waarom.
5. Commit de stap.

Kom je iets tegen dat buiten de taak valt? Meld het en ga niet zelf verder.

## 4. Afronden

1. Voer de volledige controle uit (zie "Testen" in `AGENTS.md`). Toon het echte resultaat. Faalt er iets, zeg dat dan.
2. Voeg één regel toe aan `docs/ai-gebruik.md` in shiftmee-backend.
3. Verwijder `docs/handover/<taak>.md` als dat bestaat.
4. Vraag of je mag pushen. Geef daarna een voorstel voor de tekst van de pull request, volgens het sjabloon in `.github`.
5. Stel één vraag die de docent over deze code zou kunnen stellen.
