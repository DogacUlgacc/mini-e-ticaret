package org.turkcell.service;

import org.turkcell.entity.Product;
import org.turkcell.repository.ProductRepository;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product findById(Long id) {
        return productRepository.findById(id);
    }

    public void addProduct(Product product) {
        productRepository.save(product);
    }

    public String checkStock(Long productId) {
        Product product = productRepository.findById(productId);
        if (product == null) {
            return "Product not found";
        } else if (product.getStock() <= 0) {
            return "Product has no stock";
        } else {
            return "Product " + product.getName() + "  has enough stock: " + product.getStock();
        }
    }
}
