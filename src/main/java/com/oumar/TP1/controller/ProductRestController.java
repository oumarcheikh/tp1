package com.oumar.TP1.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.exception.ApiError;
import com.oumar.TP1.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * API REST CRUD complète sur les produits — testable via Postman ou Swagger UI.
 *
 * <p>Endpoints disponibles :</p>
 * <ul>
 *   <li>{@code GET    /api/products}      — lister tous les produits</li>
 *   <li>{@code POST   /api/products}      — créer un produit</li>
 *   <li>{@code GET    /api/products/{id}} — récupérer par id</li>
 *   <li>{@code PUT    /api/products/{id}} — mettre à jour</li>
 *   <li>{@code DELETE /api/products/{id}} — supprimer</li>
 * </ul>
 */
@Validated
@RestController
@RequestMapping("/api/products")
@Tag(name = "Produits", description = "CRUD complet sur les produits")
public class ProductRestController {

    private final ProductService service;

    public ProductRestController(ProductService service) {
        this.service = service;
    }

    // -------------------------------------------------------------------------
    // GET /api/products
    // -------------------------------------------------------------------------

    @GetMapping
    @Operation(summary = "Lister tous les produits, avec filtre optionnel par nom",
               description = "Sans paramètre : renvoie tous les produits. Avec `?name=clavier` : filtre par nom (insensible à la casse).")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée avec succès")
    public List<ProductResponse> getAll(
            @RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return service.search(name);
        }
        return service.getAll();
    }

    // -------------------------------------------------------------------------
    // POST /api/products
    // -------------------------------------------------------------------------

    @PostMapping
    @Operation(summary = "Créer un produit")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé — l'en-tête Location pointe vers le nouveau produit"),
            @ApiResponse(responseCode = "400", description = "Corps invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request,
                                                  UriComponentsBuilder uriBuilder) {
        ProductResponse created = service.create(request);
        URI location = uriBuilder.path("/api/products/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // -------------------------------------------------------------------------
    // GET /api/products/{id}
    // -------------------------------------------------------------------------

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un produit par son id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé"),
            @ApiResponse(responseCode = "400", description = "Id invalide (≤ 0)",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ProductResponse getById(@Positive(message = "L'id doit être un nombre positif")
                                   @PathVariable Long id) {
        return service.getById(id);
    }

    // -------------------------------------------------------------------------
    // PUT /api/products/{id}
    // -------------------------------------------------------------------------

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un produit existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit mis à jour"),
            @ApiResponse(responseCode = "400", description = "Corps invalide ou id invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ProductResponse update(@Positive(message = "L'id doit être un nombre positif")
                                  @PathVariable Long id,
                                  @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    // -------------------------------------------------------------------------
    // DELETE /api/products/{id}
    // -------------------------------------------------------------------------

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un produit")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé"),
            @ApiResponse(responseCode = "400", description = "Id invalide (≤ 0)",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@Positive(message = "L'id doit être un nombre positif")
                       @PathVariable Long id) {
        service.delete(id);
    }
}
