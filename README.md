# VulnTrack – Suivi des failles de sécurité d'un parc informatique

Application en **architecture micro-services** (Spring Boot 4, Spring Cloud) : une entreprise recense ses actifs informatiques (serveurs, postes, applications, équipements réseau) et suit les failles de sécurité (**CVE**) détectées sur chacun, jusqu'à leur correction.

Projet réalisé dans le cadre du module **Développement des applications réparties** – IIT (Institut International de Technologie), 3e année Licence Génie Logiciel et Systèmes d'Information.

[![CI](https://github.com/RadhwenT/vulntrack/actions/workflows/ci.yml/badge.svg)](https://github.com/RadhwenT/vulntrack/actions/workflows/ci.yml) ![Java](https://img.shields.io/badge/Java-25-orange) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F) ![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-microservices-6DB33F) ![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

- **2 micro-services métiers** en relation **1 à n** (un actif → plusieurs vulnérabilités), chacun avec **sa propre base** : MySQL et MongoDB
- **3 micro-services de configuration** : Config Server, Eureka, API Gateway
- **Communication entre services** avec OpenFeign (5 scénarios)
- **Exceptions personnalisées** gérées de façon centralisée (`@ControllerAdvice`)
- **Documentation des API** avec Swagger (SpringDoc OpenAPI)
- **Entièrement conteneurisé** : 8 conteneurs démarrés par `docker compose up -d`, bases remplies automatiquement

> Une présentation du projet (rôle, composants, dictionnaire de données) est disponible dans [`docs/VulnTrack-Presentation.pdf`](docs/VulnTrack-Presentation.pdf).

---

## Fonctionnalités

| Fonctionnalité | Règle métier |
|---|---|
| Gestion du parc | Chaque actif a un nom unique, un type, une adresse IP et un environnement (PROD, TEST, DEV) |
| Signalement d'une faille | L'actif doit exister (vérifié par OpenFeign) ; pas deux fois la même CVE ouverte sur un actif |
| Gravité | Calculée à partir du score CVSS : FAIBLE (< 4), MOYENNE (< 7), ELEVEE (< 9), CRITIQUE |
| Date limite de correction | 7, 30, 90 ou 180 jours selon la gravité, **divisée par 2 si l'actif est en production** |
| Cycle de vie | OUVERTE → EN_COURS → CORRIGEE (toute autre transition est refusée) |
| Rapport de risque | Nombre de failles, failles en retard, score maximal et niveau de risque d'un actif |
| Suppression d'un actif | Refusée s'il reste des failles non corrigées ; sinon, suppression en cascade de son historique |

---

## Architecture

```mermaid
flowchart LR
    Client["Client<br/>(navigateur, Postman)"] --> GW["API Gateway<br/>proxyservice :8083"]

    GW --> A["actifservice<br/>:8081"]
    GW --> V["vulnerabiliteservice<br/>:8082"]

    V -. "OpenFeign" .-> A
    A -. "OpenFeign" .-> V

    A --> MY[("MySQL<br/>actifdb")]
    V --> MO[("MongoDB<br/>vulndb")]

    CS["configservice<br/>:8888"] -. "configuration" .-> A & V & GW & DS
    DS["discoveryservice<br/>Eureka :8761"] -. "annuaire" .-> GW
```

| Composant | Port | Rôle |
|---|---|---|
| `ConfigService` | 8888 | Config Server : configuration centralisée (dépôt Git `MyConfig`) |
| `DiscoveryService` | 8761 | Eureka Server : annuaire des micro-services |
| `ProxyService` | 8083 | API Gateway : point d'entrée unique, une route par service Eureka |
| `ActifService` | 8081 | Gestion des actifs – Spring Data JPA, **MySQL** |
| `VulnerabiliteService` | 8082 | Gestion des vulnérabilités – Spring Data MongoDB, **MongoDB** |
| `mysqldb` / `mongodb` | 3306 / 27017 | Bases de données |
| `adminer` | 8090 | Interface web pour consulter MySQL |

**Scénarios OpenFeign**

| Sens | Scénario |
|---|---|
| Vulnérabilité → Actif | Création d'une faille : l'actif existe-t-il ? est-il en production ? |
| Vulnérabilité → Actif | Détails d'une faille avec les informations de son actif |
| Actif → Vulnérabilité | Rapport de risque d'un actif |
| Actif → Vulnérabilité | Suppression refusée s'il reste des failles non corrigées |
| Actif → Vulnérabilité | Suppression en cascade de l'historique des failles corrigées |

---

## Configuration centralisée (sous-module Git)

Le Config Server lit sa configuration dans un **dépôt Git séparé**, [`vulntrack-config`](https://github.com/RadhwenT/vulntrack-config), intégré ici comme **sous-module** dans `ConfigService/src/main/resources/MyConfig`. Après le projet, il faut donc cloner la configuration à sa place :

```bash
git clone https://github.com/RadhwenT/vulntrack.git
cd vulntrack
git clone https://github.com/RadhwenT/vulntrack-config.git ConfigService/src/main/resources/MyConfig
```

(Avec `--recurse-submodules`, Git ne crée pas de vrai dossier `.git` dans `MyConfig`, et le Config Server ne trouve alors pas son dépôt une fois dans Docker.)

Dans Docker, les services se joignent par le **nom de leur conteneur** (`mysqldb`, `mongodb`, `discoveryservice`, `configservice`) au lieu de `localhost`.

---

## Lancement

**Prérequis** : Docker Desktop et Java 25.

1. **Construire les 5 `.jar`** (dans chaque dossier de service, ou dans STS : *Run As → Maven build… → `clean install`*, *Skip Tests*) :
   ```bash
   cd ActifService && ./mvnw clean package -DskipTests
   ```
2. **Démarrer l'application** :
   ```bash
   docker compose up -d --build
   docker compose ps
   ```
   Au démarrage, un service peut redémarrer une ou deux fois le temps que le Config Server et les bases soient prêts (`restart: on-failure`).
3. Les bases sont **remplies automatiquement** au premier démarrage (10 actifs, 20 vulnérabilités réelles) par les scripts du dossier `docker/`.

| Commande | Effet |
|---|---|
| `docker compose stop` / `start` | Arrêt / redémarrage, données conservées |
| `docker compose down` puis `up -d` | Bases recréées avec les données de démonstration |
| `docker logs -f actifservice` | Logs d'un service |

### Lancer depuis STS (sans Docker pour les services)

Ajouter dans `C:\Windows\System32\drivers\etc\hosts` (en administrateur) :
```
127.0.0.1   configservice discoveryservice mysqldb mongodb
```
Garder les bases dans Docker (`docker compose up -d mysqldb mongodb adminer`), puis lancer dans l'ordre : ConfigService, DiscoveryService, ActifService et VulnerabiliteService, ProxyService.

---

## Adresses utiles

| Outil | Adresse |
|---|---|
| Eureka | http://localhost:8761 |
| Config Server | http://localhost:8888/ActifService/default |
| API via la Gateway | http://localhost:8083/actifservice/api/actifs · http://localhost:8083/vulnerabiliteservice/api/vulnerabilites |
| Swagger ActifService | http://localhost:8081/swagger-ui.html |
| Swagger VulnerabiliteService | http://localhost:8082/swagger-ui.html |
| Adminer (MySQL) | http://localhost:8090 – serveur `mysqldb`, `root` / `root`, base `actifdb` |
| MongoDB Compass | `mongodb://localhost:27017` – base `vulndb` |

---

## Structure du projet

```
VulnTrack/
├── ConfigService/        Config Server (+ sous-module MyConfig)
├── DiscoveryService/     Eureka Server
├── ProxyService/         API Gateway
├── ActifService/         Micro-service des actifs (MySQL)
├── VulnerabiliteService/ Micro-service des vulnérabilités (MongoDB)
├── docker/               Scripts d'initialisation des bases
├── docs/                 Présentation PDF
└── docker-compose.yml
```

Chaque micro-service métier suit la même structure : `model/`, `repositories/`, `web/controller/`, `exceptions/`, `dto/`.

---

## Auteur

**Radhwen Trabelsi** – [Portfolio](https://radhwentrabelsi.github.io/fr/projets/vulntrack) · [GitHub](https://github.com/RadhwenT) · [LinkedIn](https://www.linkedin.com/in/radhwen-trabelsi)

> Les identifiants présents dans la configuration (`root` / `root`) sont des valeurs de développement local.
