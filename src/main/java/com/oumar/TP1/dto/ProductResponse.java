package com.oumar.TP1.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Représentation d'un produit renvoyée par l'API")
public record ProductResponse(

        @Schema(description = "Identifiant unique", example = "1")
        Long id,

        @Schema(description = "Nom du produit", example = "Clavier mécanique")
        String name,

        @Schema(description = "Prix unitaire en euros", example = "49.90")
        BigDecimal price,

        @Schema(description = "Description du produit", example = "Clavier mécanique switches rouges")
        String description,

        @Schema(description = "Quantité en stock", example = "10")
        Integer stock
) {
}
