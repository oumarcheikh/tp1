package com.oumar.TP1.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.exception.ResourceNotFoundException;
import com.oumar.TP1.security.SecurityConfig;
import com.oumar.TP1.service.ProductService;

/**
 * Tests de la couche web REST ({@link ProductRestController}).
 *
 * <p>{@link WebMvcTest} ne charge que la couche web ; le service est mocké.
 * On vérifie les trois endpoints exposés : GET /api/products,
 * POST /api/products et GET /api/products/{id}.</p>
 */
@WebMvcTest(ProductRestController.class)
@Import(SecurityConfig.class)
@DisplayName("ProductRestController - tests web")
class ProductRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService service;

    private ProductResponse sample() {
        return new ProductResponse(1L, "Clavier", new BigDecimal("49.90"), "Switches rouges");
    }

    // -------------------------------------------------------------------------
    // GET /api/products
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/products → 200 avec la liste des produits")
    void getAll_returns200() throws Exception {
        when(service.getAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Clavier"))
                .andExpect(jsonPath("$[0].price").value(49.90));
    }

    @Test
    @DisplayName("GET /api/products → 200 avec liste vide")
    void getAll_returnsEmptyList() throws Exception {
        when(service.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // -------------------------------------------------------------------------
    // POST /api/products
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/products → 201 avec en-tête Location et corps")
    void create_returns201_withLocation() throws Exception {
        ProductRequest request = new ProductRequest("Clavier", new BigDecimal("49.90"), "Switches rouges");
        when(service.create(any(ProductRequest.class))).thenReturn(sample());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/products/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Clavier"));
    }

    @Test
    @DisplayName("POST /api/products → 400 quand le nom est vide")
    void create_returns400_whenNameBlank() throws Exception {
        String body = "{\"name\":\"\",\"price\":10.0,\"description\":\"ok\"}";

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    @DisplayName("POST /api/products → 400 quand le prix est nul")
    void create_returns400_whenPriceNull() throws Exception {
        String body = "{\"name\":\"Produit\",\"price\":null,\"description\":\"ok\"}";

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    @Test
    @DisplayName("POST /api/products → 400 quand le prix est négatif")
    void create_returns400_whenPriceNegative() throws Exception {
        String body = "{\"name\":\"Produit\",\"price\":-5.0,\"description\":\"ok\"}";

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    // -------------------------------------------------------------------------
    // GET /api/products/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/products/{id} → 200 quand le produit existe")
    void getById_returns200() throws Exception {
        when(service.getById(1L)).thenReturn(sample());

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Clavier"))
                .andExpect(jsonPath("$.price").value(49.90))
                .andExpect(jsonPath("$.description").value("Switches rouges"));
    }

    @Test
    @DisplayName("GET /api/products/{id} → 404 quand le produit est absent")
    void getById_returns404() throws Exception {
        when(service.getById(99L)).thenThrow(ResourceNotFoundException.of("Produit", 99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Produit introuvable avec l'id 99"));
    }

    @Test
    @DisplayName("GET /api/products/{id} → 400 quand l'id est négatif (@Positive)")
    void getById_returns400_whenIdNegative() throws Exception {
        mockMvc.perform(get("/api/products/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.id").exists());
    }

    // -------------------------------------------------------------------------
    // PUT /api/products/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PUT /api/products/{id} → 200 avec le produit mis à jour")
    void update_returns200() throws Exception {
        ProductRequest request = new ProductRequest("Clavier Pro", new BigDecimal("59.90"), "RGB");
        ProductResponse updated = new ProductResponse(1L, "Clavier Pro", new BigDecimal("59.90"), "RGB");
        when(service.update(eq(1L), any(ProductRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clavier Pro"))
                .andExpect(jsonPath("$.price").value(59.90));
    }

    @Test
    @DisplayName("PUT /api/products/{id} → 404 quand le produit est absent")
    void update_returns404() throws Exception {
        when(service.update(eq(99L), any(ProductRequest.class)))
                .thenThrow(ResourceNotFoundException.of("Produit", 99L));

        mockMvc.perform(put("/api/products/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"price\":10.0,\"description\":\"ok\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("PUT /api/products/{id} → 400 quand le corps est invalide")
    void update_returns400_whenInvalidBody() throws Exception {
        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"price\":-1,\"description\":\"ok\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    // -------------------------------------------------------------------------
    // DELETE /api/products/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("DELETE /api/products/{id} → 204 quand le produit est supprimé")
    void delete_returns204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    @DisplayName("DELETE /api/products/{id} → 404 quand le produit est absent")
    void delete_returns404() throws Exception {
        doThrow(ResourceNotFoundException.of("Produit", 99L)).when(service).delete(99L);

        mockMvc.perform(delete("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("DELETE /api/products/{id} → 400 quand l'id est négatif")
    void delete_returns400_whenIdNegative() throws Exception {
        mockMvc.perform(delete("/api/products/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.id").exists());
    }
}
