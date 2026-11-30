# Examen Systèmes Distribués : Gestion de commandes (Event Sourcing + CQRS)

**Filière** : GLSID / II-BDCC, ENSET Mohammedia, UH2C
**Réalisé par** : Rouissiya Zouhair
**Encadrant** : Pr. Mohamed YOUSSFI

## Table des matières

1. Introduction
2. Architecture technique
3. Diagramme de classes global
4. Technologies et versions
5. Déploiement d'Axon Server et de Kafka
6. Customer-Service
7. Inventory-Service
8. Order-Service
9. Services techniques : Eureka, Config Server, Gateway
10. Analytics temps réel avec Kafka Streams
11. Frontend Angular
12. Sécurité avec Keycloak (OAuth2 / OIDC)
13. Déploiement avec Docker Compose
14. Tests et validation
15. Conclusion

## 1. Introduction

Ce projet est un système distribué de gestion de commandes de produits appartenant à des clients. Il repose sur une architecture pilotée par les événements qui respecte les deux patterns **Event Sourcing** et **CQRS**.

Chaque micro-service fonctionnel (Customer, Inventory, Order) est découplé en deux parties indépendantes :

- la **partie commande** (`command/`) : agrégats Axon, commandes, contrôleurs d'écriture. Elle ne produit que des événements stockés dans Axon Server ;
- la **partie query** (`query/`) : projections JPA vers MySQL, gestionnaires de requêtes, contrôleurs de lecture. Elle se construit uniquement en consommant les événements.

Les deux parties ne partagent que le module `common-api` (événements, énumérations et DTO échangés entre services) et ne communiquent qu'à travers Axon Server.

## 2. Architecture technique

```mermaid
flowchart LR
    subgraph Client
        A[Angular 21<br/>:4200]
    end
    KC[Keycloak<br/>:8080]
    subgraph Infra
        EU[Discovery Eureka<br/>:8761]
        CF[Config Service<br/>:9999]
    end
    GW[Gateway<br/>:8888]
    subgraph Microservices
        CS[Customer-Service<br/>:8081]
        IS[Inventory-Service<br/>:8082]
        OS[Order-Service<br/>:8083]
        AN[Analytics-Service<br/>:8084<br/>Kafka Streams]
    end
    AX[(Axon Server<br/>:8024 / :8124<br/>Event Store)]
    DB[(MySQL<br/>:3306)]
    KF[(Kafka<br/>:9092)]

    A -->|OIDC| KC
    A -->|Bearer JWT /api| GW
    GW --> CS
    GW --> IS
    GW --> OS
    GW --> AN
    CS & IS & OS <-->|commandes, événements, requêtes| AX
    CS & IS & OS -->|projections| DB
    OS -->|orders-topic| KF
    KF --> AN
    GW -.-> EU
    CS & IS & OS & AN -.-> EU
    CS & IS & OS & AN & GW -.-> CF
    CS & IS & OS & AN -.->|JWKS| KC
```

| Composant | Port | Rôle |
|---|---|---|
| discovery-service | 8761 | Eureka Server |
| config-service | 9999 | Spring Cloud Config (profil native, dossier `config-repo`) |
| gateway-service | 8888 | Spring Cloud Gateway, routes `lb://` |
| customer-service | 8081 | Clients |
| inventory-service | 8082 | Catégories et produits |
| order-service | 8083 | Commandes et lignes de commande, publication Kafka |
| analytics-service | 8084 | Kafka Streams, fenêtres de 5 secondes |
| ecom-frontend | 4200 | Application Angular |
| Axon Server | 8024 (UI), 8124 (gRPC) | Event store et bus de commandes, d'événements et de requêtes |
| Kafka | 9092 (réseau Docker), 29092 (hôte) | Flux des commandes pour l'analytique |
| MySQL | 3306 | Une base par service : `customer_db`, `inventory_db`, `order_db` |
| Keycloak | 8080 | Serveur d'authentification OAuth2 / OIDC |
| phpMyAdmin | 8085 | Administration MySQL |

### Flux d'une commande de produits

1. Le client Angular envoie `POST /api/commands/orders/create` avec son jeton JWT.
2. La Gateway route la requête vers `order-service`.
3. Le contrôleur interroge, par le bus de requêtes Axon, `customer-service` (`GetCustomerByIdQuery`) et `inventory-service` (`GetProductByIdQuery`) pour vérifier le client, la disponibilité et le stock, puis récupère le prix unitaire de chaque produit.
4. `CreateOrderCommand` est envoyée ; l'agrégat `OrderAggregate` valide les règles et applique `OrderCreatedEvent`.
5. L'événement est stocké dans Axon Server. La projection `OrderEventHandler` alimente MySQL, et `OrderKafkaPublisher` publie `OrderKafkaEvent` dans `orders-topic`.
6. `analytics-service` agrège les messages par fenêtre de 5 secondes (nombre et total des commandes).

## 3. Diagramme de classes global

```mermaid
classDiagram
    class Customer {
        +String id
        +String name
        +String address
        +String email
        +String phone
    }
    class Category {
        +String id
        +String name
        +String description
    }
    class Product {
        +String id
        +String name
        +double price
        +int quantity
        +ProductState state
    }
    class Order {
        +String id
        +String customerId
        +LocalDate orderDate
        +LocalDate deliveryDate
        +String deliveryAddress
        +OrderStatus status
        +getTotal() double
    }
    class OrderLine {
        +String id
        +String productId
        +int quantity
        +double unitPrice
        +double discount
        +getTotal() double
    }
    class ProductState {
        <<enumeration>>
        AVAILABLE
        OUT_OF_STOCK
        IN_PRODUCTION
        ABANDONED
    }
    class OrderStatus {
        <<enumeration>>
        CREATED
        ACTIVATED
        CANCELED
        IN_PREPARATION
        SHIPPED
        DELIVERED
    }
    class CustomerAggregate
    class CategoryAggregate
    class ProductAggregate
    class OrderAggregate
    class CustomerCreatedEvent
    class CustomerUpdatedEvent
    class CategoryCreatedEvent
    class CategoryUpdatedEvent
    class ProductCreatedEvent
    class ProductUpdatedEvent
    class ProductStockUpdatedEvent
    class ProductStateChangedEvent
    class OrderCreatedEvent
    class OrderStatusChangedEvent
    class OrderKafkaEvent

    Category "1" --> "*" Product : contient
    Order "1" *-- "1..*" OrderLine : lignes
    Order "*" ..> "1" Customer : customerId
    OrderLine "*" ..> "1" Product : productId
    Product --> ProductState
    Order --> OrderStatus

    CustomerAggregate ..> CustomerCreatedEvent : apply
    CustomerAggregate ..> CustomerUpdatedEvent : apply
    CategoryAggregate ..> CategoryCreatedEvent : apply
    CategoryAggregate ..> CategoryUpdatedEvent : apply
    ProductAggregate ..> ProductCreatedEvent : apply
    ProductAggregate ..> ProductUpdatedEvent : apply
    ProductAggregate ..> ProductStockUpdatedEvent : apply
    ProductAggregate ..> ProductStateChangedEvent : apply
    OrderAggregate ..> OrderCreatedEvent : apply
    OrderAggregate ..> OrderStatusChangedEvent : apply
    OrderCreatedEvent ..> OrderKafkaEvent : publication Kafka
```

Les entités (`Customer`, `Category`, `Product`, `Order`, `OrderLine`) appartiennent à la partie query. Les liens entre services (`customerId`, `productId`) sont de simples identifiants : il n'y a aucune relation JPA entre deux bases.

## 4. Technologies et versions

| Élément | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.15 |
| Spring Cloud | 2025.0.3 |
| Axon Framework | 4.13.1 (sérialiseur Jackson) |
| Axon Server | image `docker.axoniq.io/axoniq/axonserver:latest` |
| Kafka / Kafka Streams | image `apache/kafka:3.9.1` (mode KRaft), client géré par Spring Boot |
| MySQL | 8.4 |
| Keycloak | 26.4 |
| Angular | 21.2, Bootstrap 5.3, keycloak-angular 21, keycloak-js 26, Chart.js |
| springdoc-openapi | 2.8.9 |

Le choix de Spring Boot 3.5.x plutôt que 4.x vient d'Axon 4, dont le sérialiseur Jackson n'est pas compatible avec Jackson 3.

## 5. Déploiement d'Axon Server et de Kafka

Les deux sont déployés par `docker-compose.yml` (voir section 13). Pour ne démarrer que l'infrastructure :

```powershell
docker compose up -d mysql axonserver kafka keycloak
```

- **Axon Server** : mode standalone (`AXONIQ_AXONSERVER_STANDALONE=true`). L'interface est sur `http://localhost:8024`, le port gRPC sur `8124`. Les événements sont persistés dans les volumes `axonserver-data` et `axonserver-events`.
- **Kafka** : un seul nœud en mode KRaft (broker et contrôleur). Deux listeners : `kafka:9092` pour les conteneurs et `localhost:29092` pour les services lancés depuis l'IDE. Les topics `orders-topic` et `orders-analytics-topic` sont créés par `analytics-service` au démarrage (`KafkaTopicsConfig`).

## 6. Customer-Service

Package de base : `rouissiya.zouhair.customer_service`.

```
command/  aggregates/CustomerAggregate  commands/  controllers/CustomerCommandController  dto/
query/    entities/Customer  repositories/  handlers/{CustomerEventHandler,CustomerQueryHandler}  queries/  controllers/CustomerQueryController
security/ SecurityConfig  JwtAuthConverter
```

| Type | Éléments |
|---|---|
| Commandes | `CreateCustomerCommand`, `UpdateCustomerCommand` |
| Événements (common-api) | `CustomerCreatedEvent`, `CustomerUpdatedEvent` |
| Règles | nom obligatoire, adresse mail contenant `@` |

| Endpoint | Rôle requis |
|---|---|
| `POST /commands/customers/create` | ADMIN |
| `PUT /commands/customers/update` | ADMIN |
| `GET /commands/customers/events/{customerId}` | ADMIN (flux des événements de l'agrégat) |
| `GET /query/customers/all` | USER ou ADMIN |
| `GET /query/customers/{customerId}` | USER ou ADMIN |

Le gestionnaire de requêtes répond aussi à `GetCustomerByIdQuery` (défini dans `common-api`) pour permettre à `order-service` de vérifier l'existence d'un client sans appel HTTP.

## 7. Inventory-Service

Package de base : `rouissiya.zouhair.inventory_service`. Deux agrégats : `CategoryAggregate` et `ProductAggregate`.

| Type | Éléments |
|---|---|
| Commandes | `CreateCategoryCommand`, `UpdateCategoryCommand`, `CreateProductCommand`, `UpdateProductCommand`, `UpdateProductStockCommand`, `ChangeProductStateCommand` |
| Événements | `CategoryCreatedEvent`, `CategoryUpdatedEvent`, `ProductCreatedEvent`, `ProductUpdatedEvent`, `ProductStockUpdatedEvent`, `ProductStateChangedEvent` |

Règles métier de `ProductAggregate` :

- le prix doit être strictement positif et la quantité positive ou nulle ;
- à la création, l'état vaut `AVAILABLE` si la quantité est positive, sinon `OUT_OF_STOCK` ;
- une mise à jour du stock à 0 applique en plus `ProductStateChangedEvent(OUT_OF_STOCK)`, et un retour de stock positif repasse le produit à `AVAILABLE` ;
- un produit `ABANDONED` ne peut plus être modifié et ne peut pas être remis `AVAILABLE` sans stock.

La création d'un produit vérifie d'abord que sa catégorie existe, par `GetCategoryByIdQuery`.

| Endpoint | Rôle requis |
|---|---|
| `POST /commands/categories/create`, `PUT /commands/categories/update` | ADMIN |
| `POST /commands/products/create`, `PUT /commands/products/update` | ADMIN |
| `PUT /commands/products/stock`, `PUT /commands/products/state` | ADMIN |
| `GET /commands/{categories,products}/events/{id}` | ADMIN |
| `GET /query/categories/all`, `GET /query/categories/{id}` | USER ou ADMIN |
| `GET /query/products/all`, `/category/{categoryId}`, `/{productId}` | USER ou ADMIN |

## 8. Order-Service

Package de base : `rouissiya.zouhair.order_service`.

| Type | Éléments |
|---|---|
| Commandes | `CreateOrderCommand`, `ChangeOrderStatusCommand` |
| Événements | `OrderCreatedEvent`, `OrderStatusChangedEvent` |

Règles de `OrderAggregate` :

- au moins une ligne ; quantité positive ; remise entre 0 et 1 ; adresse de livraison obligatoire ; date de livraison postérieure à la date de commande ;
- les transitions de statut autorisées sont :

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> ACTIVATED
    ACTIVATED --> IN_PREPARATION
    IN_PREPARATION --> SHIPPED
    SHIPPED --> DELIVERED
    CREATED --> CANCELED
    ACTIVATED --> CANCELED
    IN_PREPARATION --> CANCELED
    DELIVERED --> [*]
    CANCELED --> [*]
```

Avant d'envoyer `CreateOrderCommand`, `OrderCommandController` interroge `customer-service` et `inventory-service` par le bus de requêtes Axon, refuse un produit non `AVAILABLE` ou en stock insuffisant, et remplit le prix unitaire de chaque ligne à partir du catalogue.

La partie query stocke `Order` et `OrderLine` (chargement `EAGER` des lignes, total calculé par `getTotal()`). `OrderKafkaPublisher` est un gestionnaire d'événements dans son propre processing group (`kafka-publisher`) : un rejeu des projections ne republie donc jamais de messages Kafka.

| Endpoint | Rôle requis |
|---|---|
| `POST /commands/orders/create` | USER ou ADMIN |
| `PUT /commands/orders/status` | ADMIN |
| `GET /commands/orders/events/{orderId}` | USER ou ADMIN |
| `GET /query/orders/all`, `/customer/{customerId}`, `/{orderId}` | USER ou ADMIN |

## 9. Services techniques : Eureka, Config Server, Gateway

- **discovery-service** : `@EnableEurekaServer`, sans auto-enregistrement.
- **config-service** : `@EnableConfigServer`, profil `native`, lit le dossier `config-repo` (variable `CONFIG_REPO`, montée en volume sous Docker). Chaque service ne garde en local que `spring.application.name` et `spring.config.import`.
- **config-repo** : `application.properties` commun (adresse Eureka, actuator) et un fichier par service (port, base MySQL, adresse d'Axon Server, sérialiseur Jackson, `jwk-set-uri` de Keycloak).
- **gateway-service** : sept routes `lb://` définies dans `gateway-service.properties`. Les chemins `/api/commands/...`, `/api/query/...` et `/api/analytics/...` sont redirigés vers le bon service avec `StripPrefix=1`.

## 10. Analytics temps réel avec Kafka Streams

`OrderAnalyticsTopology` construit la topologie suivante :

```
orders-topic
  -> groupBy("ALL")
  -> windowedBy(TimeWindows.ofSizeWithNoGrace(5 secondes))
  -> aggregate(OrderStats(count, total))   [store orders-stats-store]
  -> toStream -> orders-analytics-topic
```

| Endpoint | Description |
|---|---|
| `GET /analytics/stats?seconds=60` | Fenêtres des dernières secondes lues dans le state store |
| `GET /analytics/stream` | Flux SSE : la liste des fenêtres est renvoyée chaque seconde |

Chaque fenêtre contient `windowStart`, `windowEnd`, `count` et `total`.

## 11. Frontend Angular

Application Angular 21 en composants standalone avec signals et Bootstrap. Écrans : clients, catégories, produits, commandes (création avec lignes, détail, historique des événements, changement de statut) et analytics (graphique Chart.js alimenté par le flux SSE). Les actions d'écriture sont réservées au rôle ADMIN dans l'interface, et le serveur reste l'autorité finale.

En développement, `npm start` utilise un proxy (`proxy.conf.json`) qui redirige `/api` vers la Gateway. En Docker, c'est Nginx qui joue ce rôle.

## 12. Sécurité avec Keycloak (OAuth2 / OIDC)

- Realm `ecom-realm`, importé au démarrage depuis `keycloak/ecom-realm.json`.
- Client public `ecom-frontend` (flux Authorization Code avec PKCE).
- Rôles de realm `USER` et `ADMIN`. Utilisateurs de test : `user1` (USER) et `admin1` (USER, ADMIN), mot de passe `1234`.
- Chaque micro-service est un resource server : il valide la signature des jetons avec le `jwk-set-uri` de Keycloak, et `JwtAuthConverter` transforme `realm_access.roles` en autorités utilisées par `@PreAuthorize`.

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant A as Angular
    participant K as Keycloak
    participant G as Gateway
    participant S as Micro-service
    U->>A: Ouvre l'application
    A->>K: Redirection OIDC (code + PKCE)
    K-->>A: Jeton d'accès JWT
    A->>G: GET /api/query/orders/all (Bearer)
    G->>S: Transmet le jeton
    S->>K: Clés publiques (JWKS)
    S-->>G: 200 (ou 401 / 403)
    G-->>A: Réponse
```

## 13. Déploiement avec Docker Compose

Chaque service Spring possède un `Dockerfile` basé sur `eclipse-temurin:21-jre` qui copie le jar construit. Construction puis démarrage :

```powershell
.\mvnw.cmd clean package -DskipTests
cd ecom-frontend; npm ci; npm run build; cd ..
docker compose up -d --build
```

Le fichier `docker-compose.yml` définit le réseau `ecom-net`, les volumes de données et l'ordre de démarrage : MySQL, Discovery et Config (avec healthchecks), puis les micro-services, la Gateway et le frontend. Les variables d'environnement (`MYSQL_HOST`, `AXON_SERVER_HOST`, `KAFKA_BOOTSTRAP`, `KEYCLOAK_URL`, `EUREKA_URL`, `CONFIG_SERVICE_URL`) remplacent les valeurs `localhost` par défaut des fichiers de `config-repo`.

| URL | Service |
|---|---|
| http://localhost:4200 | Application Angular |
| http://localhost:8888 | Gateway |
| http://localhost:8761 | Eureka |
| http://localhost:8024 | Axon Server |
| http://localhost:8080 | Keycloak (admin / admin) |
| http://localhost:8085 | phpMyAdmin |

## 14. Tests et validation

Obtenir un jeton :

```powershell
curl.exe -s -d "grant_type=password&client_id=ecom-frontend&username=admin1&password=1234" http://localhost:8080/realms/ecom-realm/protocol/openid-connect/token
```

Scénario de test (avec `$TOKEN` le champ `access_token` obtenu) :

| Étape | Requête | Résultat attendu |
|---|---|---|
| 1 | `POST /api/commands/customers/create` | Identifiant du client |
| 2 | `POST /api/commands/categories/create` puis `POST /api/commands/products/create` | Identifiants créés |
| 3 | `GET /api/query/customers/all`, `GET /api/query/products/all` | Données projetées dans MySQL |
| 4 | `GET /api/commands/customers/events/{id}` | Flux des événements de l'agrégat |
| 5 | `POST /api/commands/orders/create` avec un client et des produits valides | Commande créée |
| 6 | Même requête avec un produit inconnu | Erreur, aucune commande créée |
| 7 | `PUT /api/commands/orders/status` avec une transition invalide | Erreur de transition |
| 8 | Créer plusieurs commandes en quelques secondes puis `GET /api/analytics/stats` | Une entrée par fenêtre de 5 s avec `count` et `total` |
| 9 | Requête sans jeton | 401 |
| 10 | Commande d'écriture avec le jeton de `user1` | 403 |

### Captures d'écran

**Eureka** : les cinq services Spring enregistrés (analytics, customer, gateway, inventory, order).

![Eureka](screenshots/01-eureka.jpg)

**Axon Server** : les trois micro-services `customer-service`, `inventory-service` et `order-service` connectés au contexte `default`.

![Axon Server](screenshots/02-axon-server.jpg)

**Keycloak** : le realm `ecom-realm` et ses deux utilisateurs `admin1` et `user1`.

![Keycloak](screenshots/03-keycloak-realm.jpg)

**Frontend, liste des commandes** : page Commandes affichée pour `user1`, avec les statuts et les totaux.

![Commandes](screenshots/04-frontend-orders.jpg)

**Frontend, analytics temps réel** : nombre et total des commandes par fenêtre de 5 secondes, alimentés par Kafka Streams.

![Analytics](screenshots/05-frontend-analytics.jpg)

## 15. Conclusion

Le système respecte la séparation commande / query dans chaque micro-service, avec Axon Server comme unique canal de communication entre les deux parties et entre les services. La sécurité est centralisée dans Keycloak, les services techniques (Eureka, Config, Gateway) sont en place, et l'analytique temps réel repose sur Kafka Streams. Pistes d'amélioration : saga de réservation de stock à la création d'une commande, suivi en temps réel du statut d'une commande par subscription query, et tests automatisés des agrégats avec les fixtures Axon.
