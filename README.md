# Spring AMQP Demo - Architecture Microservices avec RabbitMQ

Ce projet est une démonstration d'une architecture microservices utilisant Spring Boot et RabbitMQ pour la communication asynchrone. Il illustre différents modèles d'échange de messages (Direct, Fanout, Topic).

## Architecture du Projet

Le projet est composé de 4 services principaux :

1.  **ConfigServer (Port 8888)** :

    - Ce n'est pas un serveur de configuration Spring Cloud classique.
    - Son rôle ici est de **provisionner la topologie RabbitMQ** (création des Exchanges, Queues et Bindings) au démarrage.
    - Il doit être lancé en premier pour s'assurer que l'infrastructure RabbitMQ est prête.

2.  **order-service (Port 8080)** :

    - **Rôle** : Producteur de messages.
    - Expose des endpoints REST pour simuler des commandes et envoyer des messages à RabbitMQ.
    - Utilise Swagger UI pour faciliter les tests.

3.  **inventory-service (Port 8081)** :

    - **Rôle** : Consommateur.
    - Écoute sur la queue `queue.inventory`.
    - Traite les messages liés à l'inventaire.

4.  **emailing-service (Port 8082)** :
    - **Rôle** : Consommateur.
    - Écoute sur les queues `queue.email.user` et `queue.email.admin`.
    - Traite les notifications par email (simulation).

## Topologie RabbitMQ

Les échanges et files d'attente suivants sont configurés (via `ConfigServer`) :

- **Direct Exchange (`exchange.inventory`)** :
  - Route les messages vers `queue.inventory` avec la clé de routage `inventory.key`.
- **Fanout Exchange (`exchange.fanout`)** :
  - Diffuse les messages à toutes les queues liées : `queue.inventory` et `queue.email.user`.
- **Topic Exchange (`exchange.topic.email`)** :
  - Route vers `queue.email.user` si la clé est `email.role.user`.
  - Route vers `queue.email.admin` si la clé est `email.role.admin`.
  - Route vers les deux queues si la clé commence par `email.role.all`.

## Prérequis

- Java 17 ou supérieur
- Maven
- Docker (pour RabbitMQ)

## Installation et Démarrage

### 1. Démarrer RabbitMQ

Utilisez la commande Docker suivante pour lancer une instance RabbitMQ avec le plugin de management activé :

```bash
docker run -d --hostname my-rabbit --name RabbitMQ -p 15672:15672 -p 5672:5672 rabbitmq:3.13-management
```

Accédez à l'interface de gestion RabbitMQ sur [http://localhost:15672](http://localhost:15672) (Login: `guest` / Password: `guest`).

### 2. Configuration de l'Environnement (⚠️ IMPORTANT)

> **ATTENTION :** Pour permettre la désérialisation des objets `OrderDto` entre les services, il est **CRITIQUE** de définir la variable d'environnement suivante pour chaque service. Sans cela, les consommateurs rejetteront les messages.

```properties
SPRING_AMQP_DESERIALIZATION_TRUST_ALL=true
```

### 3. Lancer les Microservices

Il est recommandé de les lancer dans cet ordre :

1.  **ConfigServer** (pour créer les queues/exchanges)
2.  **inventory-service**
3.  **emailing-service**
4.  **order-service**

Vous pouvez les lancer via votre IDE ou en ligne de commande avec Maven :

```bash
cd ConfigServer
mvn spring-boot:run -Dspring-boot.run.arguments=--SPRING_AMQP_DESERIALIZATION_TRUST_ALL=true

# Dans un nouveau terminal
cd ../inventory-service
mvn spring-boot:run -Dspring-boot.run.arguments=--SPRING_AMQP_DESERIALIZATION_TRUST_ALL=true

# Dans un nouveau terminal
cd ../emailing-service
mvn spring-boot:run -Dspring-boot.run.arguments=--SPRING_AMQP_DESERIALIZATION_TRUST_ALL=true

# Dans un nouveau terminal
cd ../order-service
mvn spring-boot:run -Dspring-boot.run.arguments=--SPRING_AMQP_DESERIALIZATION_TRUST_ALL=true
```

## Utilisation et Tests

Une fois tous les services démarrés, vous pouvez utiliser **Swagger UI** sur le `order-service` pour envoyer des messages.

Accédez à : [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Scénarios de Test

1.  **Test Direct Exchange (Inventaire)**

    - Utilisez l'endpoint `POST /orders/sendInventory`.
    - Envoyez un JSON comme : `{"id": 1, "productId": 101, "customerUsername": "user1", "price": 1000.0}`.
    - **Résultat** : Le message doit apparaître dans les logs de `inventory-service`.

2.  **Test Fanout Exchange (Diffusion)**

    - Utilisez l'endpoint `POST /orders/sendFanout`.
    - **Résultat** : Le message doit apparaître dans les logs de `inventory-service` (via `queue.inventory`) ET `emailing-service` (via `queue.email.user`).

3.  **Test Topic Exchange (Email User)**

    - Utilisez l'endpoint `POST /orders/sendUserEmail`.
    - **Résultat** : Seul `emailing-service` reçoit le message (via `queue.email.user`).

4.  **Test Topic Exchange (Email Admin)**

    - Utilisez l'endpoint `POST /orders/sendAdminEmail`.
    - **Résultat** : Seul `emailing-service` reçoit le message (via `queue.email.admin`).

5.  **Test Topic Exchange (Tous les rôles)**
    - Utilisez l'endpoint `POST /orders/sendEmailToAllRoles`.
    - **Résultat** : `emailing-service` reçoit le message deux fois (une fois pour user, une fois pour admin) ou selon la configuration de vos listeners.
