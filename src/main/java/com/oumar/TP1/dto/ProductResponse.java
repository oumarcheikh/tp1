package com.oumar.TP1.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Données renvoyées au client pour représenter un produit.
 *
 * <p>Bonne pratique : un DTO de sortie permet de choisir précisément les
 * champs exposés (ici on expose l'id, contrairement au DTO d'entrée) sans
 * fuiter la structure interne de l'entité.</p>
 */
@Schema(description = "Représentation d'un produit renvoyée par l'API")
public record ProductResponse(

        @Schema(description = "Identifiant unique", example = "1")
        Long id,

        @Schema(description = "Nom du produit", example = "Clavier mécanique")
        String name,

        @Schema(description = "Prix unitaire en euros", example = "49.90")
        BigDecimal price,

        @Schema(description = "Description du produit", example = "Clavier mécanique switches rouges")
        String description
) {
}
