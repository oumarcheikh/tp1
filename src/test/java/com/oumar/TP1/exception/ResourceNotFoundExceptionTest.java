package com.oumar.TP1.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de {@link ResourceNotFoundException}.
 *
 * <p>Tests purs Java, aucun contexte Spring : rapides et ciblés.</p>
 */
@DisplayName("ResourceNotFoundException - tests unitaires")
class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("constructeur : conserve le message fourni")
    void constructor_storesMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("message test");
        assertThat(ex.getMessage()).isEqualTo("message test");
    }

    @Test
    @DisplayName("of() : génère un message standardisé avec le nom de ressource et l'id")
    void of_buildsStandardMessage() {
        ResourceNotFoundException ex = ResourceNotFoundException.of("Produit", 42L);
        assertThat(ex.getMessage()).isEqualTo("Produit introuvable avec l'id 42");
    }

    @Test
    @DisplayName("of() : fonctionne avec un id de type String")
    void of_worksWithStringId() {
        ResourceNotFoundException ex = ResourceNotFoundException.of("Catégorie", "electronics");
        assertThat(ex.getMessage()).contains("electronics");
    }
}
