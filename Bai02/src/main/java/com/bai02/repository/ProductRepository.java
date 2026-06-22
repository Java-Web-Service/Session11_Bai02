package com.bai02.repository;

import com.bai02.entity.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);
    Product save(Product product);
}