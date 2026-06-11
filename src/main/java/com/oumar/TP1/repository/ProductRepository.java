package com.oumar.TP1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oumar.TP1.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Recherche insensible à la casse sur le nom (génère un LIKE %name%). */
    List<Product> findByNameContainingIgnoreCase(String name);
}
