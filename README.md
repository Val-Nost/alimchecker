# Alimchecker

Backend Spring Boot pour une application de gestion alimentaire, macros, stock cuisine, recettes, batch cooking et planning.

## Stack

- Java 21
- Spring Boot
- Spring Security avec JWT stateless
- Spring Data JPA
- PostgreSQL en local/prod
- H2 pour les tests

## Configuration

Variables d'environnement utiles :

```text
DB_URL=jdbc:postgresql://localhost:5432/alimchecker
DB_USERNAME=alimchecker
DB_PASSWORD=alimchecker
JWT_SECRET=change-this-secret-in-production
JWT_TTL_SECONDS=86400
JPA_DDL_AUTO=update
FLYWAY_ENABLED=false
```

## Endpoints MVP

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/me`
- `PUT /api/me`
- `DELETE /api/me`
- `GET /api/stock`
- `GET /api/stock/expiring?days=7`
- `POST /api/stock`
- `PUT /api/stock/{id}`
- `DELETE /api/stock/{id}`
- `GET /api/nutrition-goals`
- `POST /api/nutrition-goals`
- `GET /api/recipes`
- `POST /api/recipes`
- `POST /api/recipes/{id}/execute`
- `GET /api/recipes/suggestions/from-stock`
- `GET /api/recipes/suggestions/by-ingredient/{productId}`
- `GET /api/prepared-meals`
- `POST /api/prepared-meals/{id}/consume`
- `POST /api/prepared-meals/{id}/waste`
- `GET /api/meals?start=YYYY-MM-DD&end=YYYY-MM-DD`
- `POST /api/meals`
- `GET /api/meals/calendar?start=YYYY-MM-DD&end=YYYY-MM-DD`
- `GET /api/meal-plans?start=YYYY-MM-DD&end=YYYY-MM-DD`
- `POST /api/meal-plans`

Les routes hors `/api/auth/**` attendent `Authorization: Bearer <token>`.
