package com.oumar.TP1.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oumar.TP1.dto.ProductRequest;
import com.oumar.TP1.dto.ProductResponse;
import com.oumar.TP1.exception.ResourceNotFoundException;
import com.oumar.TP1.mapper.ProductMapper;
import com.oumar.TP1.model.Product;
import com.oumar.TP1.repository.ProductRepository;

/**
 * Logique métier autour des produits.
 *
 * <p>Bonnes pratiques illustrées :</p>
 * <ul>
 *   <li>injection par constructeur (dépendances {@code final}, testable),</li>
 *   <li>le service expose des DTOs et ne laisse jamais fuiter l'entité JPA,</li>
 *   <li>gestion transactionnelle explicite ({@code @Transactional}),</li>
 *   <li>lève une exception métier quand une ressource est absente.</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final String RESOURCE = "Produit";

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /** Renvoie tous les produits. */
    public List<ProductResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    /** Renvoie un produit par son id, ou lève {@link ResourceNotFoundException}. */
    public ProductResponse getById(Long id) {
        Product product = findOrThrow(id);
        return mapper.toResponse(product);
    }

    /** Crée un nouveau produit et renvoie sa représentation persistée. */
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product saved = repository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    /** Met à jour un produit existant, ou lève {@link ResourceNotFoundException}. */
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        mapper.updateEntity(product, request);
        return mapper.toResponse(repository.save(product));
    }

    /** Supprime un produit existant, ou lève {@link ResourceNotFoundException}. */
    @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);
        repository.delete(product);
    }

    private Product findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, id));
    }
}
