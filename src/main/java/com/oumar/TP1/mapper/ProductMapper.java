package com.oumar.TP1.mapper;

import org.springframework.stereotype.Component;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.model.Product;

/**
 * Convertit entre l'entité {@link Product} et ses DTOs.
 *
 * <p>Bonne pratique : isoler la logique de conversion dans une classe dédiée
 * garde le service et le controller propres (Single Responsibility). On le fait
 * ici « à la main » pour rester pédagogique ; en production on pourrait utiliser
 * MapStruct pour générer ce code automatiquement.</p>
 */
@Component
public class ProductMapper {

    /** Crée une nouvelle entité à partir des données reçues du client. */
    public Product toEntity(ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setPrice(request.price());
        product.setDescription(request.description());
        return product;
    }

    /** Reporte les champs modifiables d'une requête sur une entité existante. */
    public void updateEntity(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setPrice(request.price());
        product.setDescription(request.description());
    }

    /** Transforme une entité en DTO de sortie. */
    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getDescription()
        );
    }
}
