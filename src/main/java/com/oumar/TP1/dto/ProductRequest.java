package com.oumar.TP1.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Données reçues du client pour créer ou modifier un produit.
 *
 * <p>Bonne pratique : on n'expose jamais l'entité JPA directement dans l'API.
 * Un DTO d'entrée découple le contrat de l'API du modèle de persistance et
 * centralise les règles de validation (Jakarta Bean Validation).</p>
 *
 * <p>On utilise un {@code record} (Java 16+) : immuable, concis et parfaitement
 * adapté au transport de données.</p>
 */
@Schema(description = "Données de création / modification d'un produit")
public record ProductRequest(

        @Schema(description = "Nom du produit", example = "Clavier mécanique")
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
        String name,

        @Schema(description = "Prix unitaire en euros", example = "49.90")
        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être strictement positif")
        BigDecimal price,

        @Schema(description = "Description du produit", example = "Clavier mécanique switches rouges")
        @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
        String description
) {
}
