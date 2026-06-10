package com.oumar.TP1.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.model.Product;

@DisplayName("ProductMapper - tests unitaires")
class ProductMapperTest {

    private ProductMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ProductMapper();
    }

    @Test
    @DisplayName("toEntity : tous les champs de la requête sont reportés sur l'entité")
    void toEntity_mapsAllFields() {
        ProductRequest request = new ProductRequest("Clavier", new BigDecimal("49.90"), "RGB", 10);

        Product entity = mapper.toEntity(request);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getName()).isEqualTo("Clavier");
        assertThat(entity.getPrice()).isEqualByComparingTo("49.90");
        assertThat(entity.getDescription()).isEqualTo("RGB");
        assertThat(entity.getStock()).isEqualTo(10);
    }

    @Test
    @DisplayName("toResponse : tous les champs de l'entité sont reportés dans le DTO")
    void toResponse_mapsAllFields() {
        Product entity = new Product(1L, "Clavier", new BigDecimal("49.90"), "RGB", 10);

        ProductResponse response = mapper.toResponse(entity);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Clavier");
        assertThat(response.price()).isEqualByComparingTo("49.90");
        assertThat(response.description()).isEqualTo("RGB");
        assertThat(response.stock()).isEqualTo(10);
    }

    @Test
    @DisplayName("updateEntity : les champs de la requête écrasent ceux de l'entité existante")
    void updateEntity_overwritesFields() {
        Product entity = new Product(1L, "Ancien nom", new BigDecimal("10.00"), "Ancienne desc", 3);
        ProductRequest request = new ProductRequest("Nouveau nom", new BigDecimal("99.99"), "Nouvelle desc", 20);

        mapper.updateEntity(entity, request);

        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getName()).isEqualTo("Nouveau nom");
        assertThat(entity.getStock()).isEqualTo(20);
    }

    @Test
    @DisplayName("toEntity + toResponse : aller-retour sans perte de données")
    void roundTrip_noDataLoss() {
        ProductRequest original = new ProductRequest("Souris", new BigDecimal("29.50"), "DPI 16000", 8);
        Product entity = mapper.toEntity(original);
        entity.setId(5L);
        ProductResponse response = mapper.toResponse(entity);

        assertThat(response.name()).isEqualTo(original.name());
        assertThat(response.price()).isEqualByComparingTo(original.price());
        assertThat(response.stock()).isEqualTo(original.stock());
    }
}
