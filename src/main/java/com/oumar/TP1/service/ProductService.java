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

    public List<ProductResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    /** Recherche les produits dont le nom contient {@code name} (insensible à la casse). */
    public List<ProductResponse> search(String name) {
        return repository.findByNameContainingIgnoreCase(name).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ProductResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        mapper.updateEntity(product, request);
        return mapper.toResponse(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    private Product findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, id));
    }
}
