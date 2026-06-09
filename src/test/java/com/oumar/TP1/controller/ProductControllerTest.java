package com.oumar.TP1.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.security.SecurityConfig;
import com.oumar.TP1.service.ProductService;

/**
 * Test de la couche web Thymeleaf ({@link ProductController}).
 *
 * <p>On vérifie les noms de vues, le contenu du modèle, le réaffichage du
 * formulaire en cas d'erreur de validation et les redirections (POST-Redirect-GET).
 * Le service est mocké : la vue est testée sans logique métier ni base.</p>
 */
@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
@DisplayName("ProductController - tests UI (Thymeleaf)")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    private ProductResponse sample() {
        return new ProductResponse(1L, "Clavier", new BigDecimal("49.90"), "Switches rouges");
    }

    @Test
    @DisplayName("GET /products affiche la liste")
    void list_showsProducts() throws Exception {
        when(service.getAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    @DisplayName("GET /products/new affiche un formulaire vierge")
    void newForm_showsEmptyForm() throws Exception {
        mockMvc.perform(get("/products/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"))
                .andExpect(model().attributeExists("productForm"));
    }

    @Test
    @DisplayName("POST /products valide crée le produit et redirige")
    void create_valid_redirects() throws Exception {
        when(service.create(any(ProductRequest.class))).thenReturn(sample());

        mockMvc.perform(post("/products")
                        .param("name", "Clavier")
                        .param("price", "49.90")
                        .param("description", "Switches rouges"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        verify(service).create(any(ProductRequest.class));
    }

    @Test
    @DisplayName("POST /products invalide réaffiche le formulaire avec les erreurs")
    void create_invalid_redisplaysForm() throws Exception {
        mockMvc.perform(post("/products")
                        .param("name", "")          // nom obligatoire
                        .param("price", "-1"))       // prix doit être positif
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"))
                .andExpect(model().attributeHasFieldErrors("productForm", "name", "price"));

        verify(service, never()).create(any());
    }

    @Test
    @DisplayName("GET /products/{id}/edit pré-remplit le formulaire")
    void editForm_isPrefilled() throws Exception {
        when(service.getById(1L)).thenReturn(sample());

        mockMvc.perform(get("/products/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"))
                .andExpect(model().attribute("productForm",
                        org.hamcrest.Matchers.hasProperty("name", org.hamcrest.Matchers.equalTo("Clavier"))));
    }

    @Test
    @DisplayName("POST /products/{id} met à jour et redirige")
    void update_valid_redirects() throws Exception {
        when(service.update(eq(1L), any(ProductRequest.class))).thenReturn(sample());

        mockMvc.perform(post("/products/1")
                        .param("name", "Clavier Pro")
                        .param("price", "59.90")
                        .param("description", "RGB"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        verify(service).update(eq(1L), any(ProductRequest.class));
    }

    @Test
    @DisplayName("POST /products/{id}/delete supprime et redirige")
    void delete_redirects() throws Exception {
        mockMvc.perform(post("/products/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        verify(service).delete(1L);
    }
}
