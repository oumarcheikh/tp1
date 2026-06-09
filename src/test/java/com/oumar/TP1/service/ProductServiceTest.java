package com.oumar.TP1.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.exception.ResourceNotFoundException;
import com.oumar.TP1.mapper.ProductMapper;
import com.oumar.TP1.model.Product;
import com.oumar.TP1.repository.ProductRepository;

/**
 * Test unitaire du {@link ProductService}.
 *
 * <p>Bonne pratique : on teste la logique métier <b>en isolation</b>. Le
 * repository est un mock Mockito : aucune base de données n'est démarrée, le
 * test est rapide et déterministe. On utilise le vrai {@link ProductMapper}
 * (objet simple sans dépendance) pour vérifier aussi la conversion.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService - tests unitaires")
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    // Le mapper est un POJO sans effet de bord : on injecte une vraie instance.
    private final ProductMapper mapper = new ProductMapper();

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repository, mapper);
    }

    private Product sampleEntity() {
        return new Product(1L, "Clavier", new BigDecimal("49.90"), "Switches rouges");
    }

    private ProductRequest sampleRequest() {
        return new ProductRequest("Clavier", new BigDecimal("49.90"), "Switches rouges");
    }

    @Test
    @DisplayName("getAll renvoie tous les produits convertis en DTO")
    void getAll_returnsAll() {
        when(repository.findAll()).thenReturn(List.of(sampleEntity()));

        List<ProductResponse> result = service.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Clavier");
        assertThat(result.get(0).id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getById renvoie le produit quand il existe")
    void getById_found() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEntity()));

        ProductResponse result = service.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.price()).isEqualByComparingTo("49.90");
    }

    @Test
    @DisplayName("getById lève ResourceNotFoundException quand le produit est absent")
    void getById_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create sauvegarde l'entité et renvoie le DTO persisté")
    void create_savesAndReturns() {
        when(repository.save(any(Product.class))).thenAnswer(invocation -> {
            Product toSave = invocation.getArgument(0);
            toSave.setId(1L);
            return toSave;
        });

        ProductResponse result = service.create(sampleRequest());

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Clavier");
        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("update modifie un produit existant")
    void update_existing() {
        Product existing = sampleEntity();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse result = service.update(1L,
                new ProductRequest("Clavier Pro", new BigDecimal("59.90"), "RGB"));

        assertThat(result.name()).isEqualTo("Clavier Pro");
        assertThat(result.price()).isEqualByComparingTo("59.90");
    }

    @Test
    @DisplayName("update lève ResourceNotFoundException et ne sauvegarde rien si absent")
    void update_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, sampleRequest()))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete supprime un produit existant")
    void delete_existing() {
        Product existing = sampleEntity();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    @DisplayName("delete lève ResourceNotFoundException si le produit est absent")
    void delete_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).delete(any());
    }
}
