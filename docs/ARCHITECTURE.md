# Architecture de Project-Flow-Api okok

Project-Flow-Api est un **monolithe modulaire** : une seule application Spring Boot, un seul déploiement et une base de données partagée, découpés en modules fonctionnels avec des responsabilités et des frontières explicites.

```mermaid
flowchart TB
  Client[Client REST / Swagger] --> API
  subgraph Application[Application Project-Flow-Api — un seul déploiement]
    API[Couche API\nHTTP · DTO · validation]
    subgraph Modules[Modules métier isolés]
      Auth[auth\nAuthentification]
      Catalog[catalog\nGroupes · catégories · projets]
      Tasks[task\nÉléments de tâche]
      Data[data\nImport JSON initial]
    end
    subgraph Layers[Organisation interne de chaque module métier]
      A[api] --> B[application] --> C[domain]
      B --> D[infrastructure]
      D --> DB[(MySQL / MariaDB)]
    end
    API --> Auth
    API --> Catalog
    API --> Tasks
    Data --> DB
  end
```

## Modules

| Module | Responsabilité | Contenu |
|---|---|---|
| `auth` | Inscription, connexion, comptes et mots de passe BCrypt | `api`, `application`, `domain`, `infrastructure` |
| `catalog` | Groupes, catégories, projets et recherche de projets | `api`, `application`, `domain`, `infrastructure` |
| `task` | Consultation et recherche des tâches | `api`, `application`, `domain`, `infrastructure` |
| `data` | Import idempotent des JSON historiques | Adaptateur d’import d’infrastructure |
| `security` | Filtre JWT, émission et validation des tokens | Configuration technique partagée |
| `common` | Gestion uniforme des erreurs, Jackson et OpenAPI | Composants transversaux |

## Règles de dépendance

- `api` dépend de `application` et ne contient pas de logique métier.
- `application` orchestre les cas d’usage et utilise les ports de persistance.
- `domain` contient les modèles et règles métier sans dépendre de Spring MVC, JPA ou des autres modules.
- `infrastructure` adapte les technologies externes (JPA, JDBC, JWT, fichiers) aux besoins du module.
- Un module ne lit pas directement les entités JPA d’un autre module. Les échanges futurs se feront via des contrats applicatifs ou des événements internes.
- `common` et `security` restent transversaux et ne portent pas de règles propres au catalogue ou aux tâches.

Cette organisation conserve la simplicité opérationnelle d’un monolithe et permet de développer, modifier ou remplacer un module avec un impact limité sur les autres.
