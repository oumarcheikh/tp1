package com.oumar.TP1.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.model.Product;

/**
 * Tests unitaires du {@link ProductMapper}.
 *
 * <p>Le mapper est un POJO pur (pas de dépendance Spring) : pas besoin de
 * contexte Spring ni de Mockito. On instancie directement et on vérifie chaque
 * conversion champ par champ.</p>
 *
 * <p>Bonne pratique : tester le mapper séparément garantit que les conversions
 * sont exactes indépendamment de la logique du service.</p>
 */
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
        ProductRequest request = new ProductRequest("Clavier", new BigDecimal("49.90"), "RGB");

        Product entity = mapper.toEntity(request);

        assertThat(entity.getId()).isNull();       // l'id n'est pas fourni en création
        assertThat(entity.getName()).isEqualTo("Clavier");
        assertThat(entity.getPrice()).isEqualByComparingTo("49.90");
        assertThat(entity.getDescription()).isEqualTo("RGB");
    }

    @Test
    @DisplayName("toResponse : tous les champs de l'entité sont reportés dans le DTO")
    void toResponse_mapsAllFields() {
        Product entity = new Product(1L, "Clavier", new BigDecimal("49.90"), "RGB");

        ProductResponse response = mapper.toResponse(entity);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Clavier");
        assertThat(response.price()).isEqualByComparingTo("49.90");
        assertThat(response.description()).isEqualTo("RGB");
    }

    @Test
    @DisplayName("updateEntity : les champs de la requête écrasent ceux de l'entité existante")
    void updateEntity_overwritesFields() {
        Product entity = new Product(1L, "Ancien nom", new BigDecimal("10.00"), "Ancienne desc");
        ProductRequest request = new ProductRequest("Nouveau nom", new BigDecimal("99.99"), "Nouvelle desc");

        mapper.updateEntity(entity, request);

        assertThat(entity.getId()).isEqualTo(1L);          // id intact
        assertThat(entity.getName()).isEqualTo("Nouveau nom");
        assertThat(entity.getPrice()).isEqualByComparingTo("99.99");
        assertThat(entity.getDescription()).isEqualTo("Nouvelle desc");
    }

    @Test
    @DisplayName("toEntity + toResponse : aller-retour sans perte de données")
    void roundTrip_noDataLoss() {
        ProductRequest original = new ProductRequest("Souris", new BigDecimal("29.50"), "DPI 16000");
        Product entity = mapper.toEntity(original);
        entity.setId(5L);
        ProductResponse response = mapper.toResponse(entity);

        assertThat(response.name()).isEqualTo(original.name());
        assertThat(response.price()).isEqualByComparingTo(original.price());
        assertThat(response.description()).isEqualTo(original.description());
    }
}
