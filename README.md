# TP1 — API REST Produits (démonstration des bonnes pratiques)

Application Spring Boot 3.5 / Java 21 servant de support pédagogique. Elle montre
comment construire une API REST propre, validée, documentée et testée.

## Bonnes pratiques illustrées

| Thème | Où le voir |
|-------|-----------|
| **Architecture en couches** | `controller` → `service` → `repository`, avec `dto`, `mapper`, `exception`, `config` |
| **DTO + découplage** | `dto/ProductRequest`, `dto/ProductResponse` (records). L'entité JPA n'est jamais exposée |
| **Validation** | Annotations Jakarta (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@Size`) sur `ProductRequest` + `@Valid` dans le controller |
| **Gestion d'erreurs centralisée** | `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) → réponses `ApiError` cohérentes (404, 400, 500) |
| **Documentation API** | springdoc-openapi : annotations `@Operation`, `@ApiResponse`, `@Schema` + `config/OpenApiConfig` |
| **Clean code** | Injection par constructeur, dépendances `final`, responsabilités séparées, Javadoc |
| **UI Thymeleaf (CRUD)** | `ProductController` (server-side) + `form/ProductForm` + templates `products/list`, `products/form`, fragment `fragments/layout`. Validation via `BindingResult`, patron POST-Redirect-GET, messages flash |
| **Tests JUnit 5 + Mockito** | `ProductServiceTest` (unitaire, mocks), `ProductRestControllerTest` et `ProductControllerTest` (`@WebMvcTest` + MockMvc) |

## Lancer l'application

```bash
./mvnw spring-boot:run
```

Le profil `dev` est actif par défaut : base **H2 en mémoire** + jeu de données de
démonstration (`config/DataSeeder`).

## URLs utiles

| Ressource | URL |
|-----------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Spécification OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| API REST | http://localhost:8080/api/products |
| **UI Thymeleaf (CRUD)** | http://localhost:8080/products |
| Console H2 | http://localhost:8080/h2 (JDBC URL `jdbc:h2:mem:testdb`, user `sa`/`sa`) |

## Endpoints REST

| Méthode | Chemin | Description | Code succès |
|---------|--------|-------------|-------------|
| GET | `/api/products` | Lister les produits | 200 |
| GET | `/api/products/{id}` | Récupérer un produit | 200 / 404 |
| POST | `/api/products` | Créer un produit | 201 (+ `Location`) / 400 |
| PUT | `/api/products/{id}` | Modifier un produit | 200 / 400 / 404 |
| DELETE | `/api/products/{id}` | Supprimer un produit | 204 / 404 |

## Lancer les tests

```bash
./mvnw test
```

> En production, ajouter `--spring.profiles.active=prod` et restreindre la sécurité
> (la config actuelle ouvre l'API et Swagger pour faciliter la démonstration).
