package com.bai02.service;
import com.bai02.entity.Product;
import com.bai02.repository.ProductRepository;

import java.util.Optional;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public int updateStock(String productId, int quantityChange) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }

        Product product = productOpt.get();
        int currentStock = product.getStockQuantity();
        int newStock = currentStock + quantityChange;

        if (newStock < 0) {
            throw new IllegalArgumentException("Resulting stock would be negative");
        }

        product.setStockQuantity(newStock);
        productRepository.save(product);

        return newStock;
    }
}
