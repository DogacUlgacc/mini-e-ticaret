package org.turkcell.repository;

import org.turkcell.entity.Order;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderRepository implements IRepository<Order> {
    private final Map<Long, Order> orderDB = new HashMap<>();
    private long idCounter = 1;

    @Override
    public void save(Order entity) {
        if (entity.getId() == null) {
            entity.setId(idCounter++);
        }
        orderDB.put(entity.getId(), entity);
    }

    @Override
    public void delete(Long id) {
        orderDB.remove(id);
    }

    @Override
    public Order findById(Long id) {
         return orderDB.get(id);
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orderDB.values());
    }
}
