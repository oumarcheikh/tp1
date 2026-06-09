package com.oumar.TP1.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.oumar.TP1.controller.ProductRestController;
import com.oumar.TP1.security.SecurityConfig;
import com.oumar.TP1.service.ProductService;

/**
 * Tests unitaires du {@link GlobalExceptionHandler}.
 *
 * <p>On vérifie que chaque cas d'erreur produit le bon code HTTP et le bon
 * format {@link ApiError} :</p>
 * <ul>
 *   <li>404 quand la ressource est absente ({@link ResourceNotFoundException}),</li>
 *   <li>400 avec détail des champs quand le corps JSON est invalide
 *       ({@link org.springframework.web.bind.MethodArgumentNotValidException}),</li>
 *   <li>400 quand un paramètre scalaire viole une contrainte
 *       ({@link jakarta.validation.ConstraintViolationException}).</li>
 * </ul>
 *
 * <p>On réutilise {@link ProductRestController} comme déclencheur : pas besoin
 * de créer un faux controller dédié.</p>
 */
@WebMvcTest(ProductRestController.class)
@Import(SecurityConfig.class)
@DisplayName("GlobalExceptionHandler - tests unitaires")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    @Test
    @DisplayName("404 : format ApiError correct quand la ressource est absente")
    void returns404_withApiErrorFormat() throws Exception {
        org.mockito.Mockito.when(service.getById(99L))
                .thenThrow(ResourceNotFoundException.of("Produit", 99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Produit introuvable avec l'id 99"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/api/products/99"));
    }

    @Test
    @DisplayName("400 : détail des champs invalides quand le corps JSON échoue la validation")
    void returns400_withFieldErrors_onInvalidBody() throws Exception {
        // name vide + price null → deux violations @NotBlank / @NotNull
        String invalidJson = "{\"name\":\"\",\"price\":null,\"description\":\"ok\"}";

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    @Test
    @DisplayName("400 : ConstraintViolationException quand @PathVariable viole @Positive")
    void returns400_onConstraintViolation_negativeId() throws Exception {
        // L'id -1 viole @Positive sur le PathVariable du REST controller
        mockMvc.perform(get("/api/products/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.id").exists());
    }
}
