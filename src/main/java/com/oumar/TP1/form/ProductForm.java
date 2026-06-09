package com.oumar.TP1.form;

import java.math.BigDecimal;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Objet de liaison (« form backing bean ») pour les formulaires Thymeleaf.
 *
 * <p>Bonne pratique : on n'utilise pas le record {@link ProductRequest} pour les
 * formulaires car {@code th:field} a besoin d'un bean <b>mutable</b> (getters /
 * setters) pour lier et réafficher les champs.</p>
 */
public class ProductForm {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    private String name;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être strictement positif")
    private BigDecimal price;

    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;

    public ProductForm() {
    }

    /** Pré-remplit le formulaire à partir d'un produit existant (édition). */
    public static ProductForm from(ProductResponse product) {
        ProductForm form = new ProductForm();
        form.setId(product.id());
        form.setName(product.name());
        form.setPrice(product.price());
        form.setDescription(product.description());
        return form;
    }

    /** Convertit le formulaire vers le DTO attendu par le service. */
    public ProductRequest toRequest() {
        return new ProductRequest(name, price, description);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
