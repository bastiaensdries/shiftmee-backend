# Taak 10: Kubernetes

**Doel:** de hele backend draait ook op Kubernetes, en enkel de gateway is van buiten bereikbaar. Uitbreidingen 2.2 en 2.2.2 van de opdracht.

**Branch:** `feature/kubernetes`

## Kort uitgelegd

- **Manifest:** een YAML-bestand waarin staat wat er moet draaien. Kubernetes zorgt dat het zo blijft.
- **Pod:** een draaiende container. Een **Deployment** houdt pods draaiend en maakt een nieuwe als er een verdwijnt.
- **Service:** een vaste naam en poort voor een pod, bijvoorbeeld `user-service:8082`.
- **ClusterIP:** een Service die enkel binnen Kubernetes bereikbaar is. **NodePort:** ook van buiten.
- **Secret:** een aparte plaats voor gevoelige waarden.
- **PersistentVolumeClaim:** schijfruimte die blijft bestaan als de pod verdwijnt.

## Beslist voor deze taak

| Keuze | Waarom |
|---|---|
| Kubernetes van Docker Desktop, met kubeadm | niets extra te installeren, en een NodePort werkt meteen op `localhost` |
| Docker Compose blijft bestaan | eenvoudiger voor dagelijks werk, en het hoort bij de basis van de opdracht |
| enkel de gateway is `NodePort`, op 30083 | anders kan iemand de gateway omzeilen en zelf een `X-User-Email` kiezen; 8083 kan niet, want een NodePort ligt standaard tussen 30000 en 32767 |
| één gateway | de teller van rate limiting staat in het geheugen |
| `ORGANIZER_EMAIL` als Secret, met een commando uit `.env` | de repo is openbaar; zonder dit Secret geldt `organisator@example.com` |
| wachtwoord `localdev` in een manifest | toegelaten volgens `SECURITY.md`, en de databanken zijn van buiten niet bereikbaar |
| schijf van 1 GB per databank | de gegevens overleven een herstart |
| strategie `Recreate` bij de databanken | twee databanken mogen nooit dezelfde schijf gebruiken |
| images `latest` van Docker Hub | altijd wat op `main` staat |
| een initContainer die op de databank wacht | Kubernetes kent geen `depends_on` |
| readinessProbe op de poort bij de services | een health-pagina vraagt een extra dependency, die komt pas bij Prometheus |

`docs/api.md` wijzigt niet: 8083 blijft het adres van de gateway met Docker Compose. Poort 30083 staat in de README.

## Bestanden in `k8s/`

| Bestand | Inhoud |
|---|---|
| `00-namespace.yaml` | de namespace `shiftmee` |
| `01-mysql-secret.yaml` | het wachtwoord van de twee MySQL-databanken |
| `event-db.yaml`, `registration-db.yaml`, `user-db.yaml` | schijf, Deployment en Service (ClusterIP) |
| `event-service.yaml`, `registration-service.yaml`, `user-service.yaml` | Deployment en Service (ClusterIP) |
| `api-gateway.yaml` | Deployment en Service (NodePort) |

Starten en stoppen staat in de [README](../../README.md#starten-met-kubernetes).

## Klaar als

- [x] Alle zeven pods staan op `1/1`
- [x] `GET /events` via poort 30083 geeft 200, en de Bar loopt van 18u tot 22u
- [x] `GET /users/me` via poort 30083 zonder token geeft 401, ook met een zelfgekozen `X-User-Email`
- [x] De user-service is van buiten niet bereikbaar op poort 8082
- [x] De databank krijgt na het verwijderen van haar pod een nieuwe pod met dezelfde schijf
- [ ] Met Postman en twee Google-accounts: profiel maken, kandidaat stellen en goedkeuren
- [ ] De controle op GitHub is groen

## Voor Prometheus en Grafana

- Elk krijgt een eigen bestand in `k8s/`. Prometheus bereikt de services intern, dus die blijven `ClusterIP`.
- Let op bij de gateway: ze is van buiten bereikbaar, dus haar metrics mogen niet open op poort 30083 staan.
