package org.turkcell.service;

import org.turkcell.entity.Product;
import org.turkcell.repository.ProductRepository;

import java.util.List;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product findById(Long id) {
        return productRepository.findById(id);
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public void deleteProduct(Product product) {
        productRepository.delete(product.getId());
    }

    public List<Product> findAll() {
        return productRepository.findAll();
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
