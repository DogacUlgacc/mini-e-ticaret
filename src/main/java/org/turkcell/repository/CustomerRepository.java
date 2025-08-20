package org.turkcell.repository;

import org.turkcell.entity.Customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerRepository implements IRepository<Customer> {

    private final Map<Long, Customer> customerDB = new HashMap<>();
    private long idCounter = 1;

    @Override
    public void save(Customer customer) {
        if (customer.getId() == null) {
            customer.setId(idCounter++);
        }
        customerDB.put(customer.getId(), customer);
    }


    @Override
    public void delete(Long id) {
        customerDB.remove(id);
    }

    @Override
    public Customer findById(Long id) {
        return customerDB.get(id);
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(customerDB.values());
    }
}
