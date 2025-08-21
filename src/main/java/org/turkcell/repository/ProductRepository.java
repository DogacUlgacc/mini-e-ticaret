package org.turkcell.repository;

import org.turkcell.entity.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductRepository implements IRepository<Product> {

    private final Map<Long, Product> productDB = new HashMap<>();
    private long idCounter = 1;

    @Override
    public void save(Product entity) {
        if (entity.getId() == null) {
            entity.setId(idCounter++);
        }
        productDB.put(entity.getId(), entity);
    }

    @Override
    public void delete(Long id) {
        productDB.remove(id);
    }

    @Override
    public Product findById(Long id) {
        return productDB.get(id);
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(productDB.values());
    }
}
