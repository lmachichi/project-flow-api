# Module Catalogue

## Objectif

Le module Catalogue expose les données de groupes, catégories et projets de Project-Flow-Api. Il permet de consulter les listes avec pagination et de rechercher des projets par nom ou description.

Le module est une partie du monolithe modulaire : il partage le même processus Spring Boot et la même base MySQL/MariaDB, tout en gardant ses modèles et repositories dans son propre espace fonctionnel.

## Responsabilités

- Fournir les endpoints REST de consultation du catalogue.
- Appliquer la recherche sur les projets.
- Convertir les entités JPA en modèles de domaine avant de retourner les résultats.
- Préserver les IDs et valeurs importés depuis les fichiers JSON historiques.

Le module Catalogue ne gère pas l'authentification, les tokens ou les tâches. Ces responsabilités appartiennent respectivement aux modules `auth` et `task`.

## Organisation en couches

```text
app.catalog
├── api
│   └── CatalogController.java       # Routes HTTP et paramètres de requête
├── application
│   └── CatalogService.java          # Cas d'utilisation et orchestration
├── domain
│   ├── Group.java                   # Modèle métier groupe
│   ├── Category.java                # Modèle métier catégorie
│   └── Project.java                 # Modèle métier projet
└── infrastructure
    ├── GroupEntity.java             # Mapping JPA vers pm_groups
    ├── CategoryEntity.java          # Mapping JPA vers pm_categories
    ├── ProjectEntity.java            # Mapping JPA vers pm_projects
    ├── GroupRepository.java         # Accès aux groupes
    ├── CategoryRepository.java      # Accès aux catégories
    └── ProjectRepository.java       # Accès et recherche des projets
```

### Règles de dépendance

- `api` appelle le service applicatif et ne porte pas de logique métier.
- `application` coordonne les consultations et utilise les repositories.
- `domain` représente les données métier sans annotations JPA ni dépendance aux contrôleurs.
- `infrastructure` contient les entités Hibernate et les interfaces Spring Data.
- Les autres modules ne doivent pas utiliser directement les entités JPA du Catalogue. Pour un besoin intermodule, exposer un contrat applicatif ou un événement interne.

## Endpoints

Toutes les routes sont sous `/api/v1` et nécessitent un JWT Bearer.

| Méthode | Route | Description |
|---|---|---|
| `GET` | `/api/v1/groups` | Liste paginée des groupes |
| `GET` | `/api/v1/groups/{id}` | Détail d'un groupe |
| `POST` / `PUT` / `DELETE` | `/api/v1/groups[/{id}]` | Créer, modifier ou supprimer un groupe |
| `GET` | `/api/v1/categories` | Liste paginée des catégories |
| `GET` | `/api/v1/categories/{id}` | Détail d'une catégorie |
| `POST` / `PUT` / `DELETE` | `/api/v1/categories[/{id}]` | Créer, modifier ou supprimer une catégorie |
| `GET` | `/api/v1/projects` | Liste paginée des projets |
| `GET` | `/api/v1/projects/{id}` | Détail d'un projet |
| `POST` / `PUT` / `DELETE` | `/api/v1/projects[/{id}]` | Créer, modifier ou supprimer un projet |
| `GET` | `/api/v1/projects?search=texte` | Recherche dans le nom et la description des projets |

Spring Data accepte les paramètres de pagination et de tri, par exemple :

```text
GET /api/v1/projects?page=0&size=20&sort=name,asc
GET /api/v1/projects?search=maintenance&page=0&size=10
```

Les créations demandent un `id` explicite pour rester compatibles avec les identifiants historiques importés. Exemple de création de projet :

```json
{"id": 900, "name": "Nouveau projet", "description": "Description", "categoryId": 62}
```

Toutes les routes API nécessitent un token JWT. Une suppression ne cible que l'enregistrement fourni par son ID.

Exemple de réponse paginée (format Spring Data) :

```json
{
  "content": [
    {
      "id": 76,
      "name": "Maintenance informatique",
      "description": "...",
      "createdDate": "2026-05-08 15:13:21.2235270",
      "categoryId": 62,
      "updatedDate": "2026-06-28 14:30:58.5505410"
    }
  ],
  "number": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

## Modèle et persistance

| Modèle | Table | Champs |
|---|---|---|
| `Group` | `pm_groups` | `id`, `name`, `description`, `createdDate`, `updatedDate` |
| `Category` | `pm_categories` | `id`, `name`, `description`, `createdDate`, `updatedDate`, `groupId` |
| `Project` | `pm_projects` | `id`, `name`, `description`, `createdDate`, `categoryId`, `updatedDate` |

Les IDs issus des JSON sont utilisés comme clés primaires afin de conserver les références existantes. Les dates sont gardées sous forme de texte pour préserver le format et les fractions de seconde de la source.

L'import initial est géré par `app.data.JsonImportRunner`, et non par les endpoints du Catalogue. Il charge `Groups.json`, `Categories.json` et `Projects.json` avec un upsert fondé sur l'ID; les fichiers sources ne sont pas modifiés.

## Évolution du module

Pour ajouter une fonction Catalogue :

1. Définir ou mettre à jour le modèle métier dans `domain`.
2. Ajouter le cas d'utilisation dans `application`.
3. Ajouter le mapping JPA et les requêtes nécessaires dans `infrastructure`.
4. Exposer l'opération dans `api` avec validation et DTO adaptés.
5. Mettre à jour cette documentation et la définition OpenAPI.
