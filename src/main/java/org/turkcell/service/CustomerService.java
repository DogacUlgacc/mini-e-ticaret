package org.turkcell.service;

import org.turkcell.entity.Customer;
import org.turkcell.repository.CustomerRepository;

import java.util.ArrayList;
import java.util.List;

public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id);
    }

    public void createCustomer(Customer customer) {
         customerRepository.save(customer);
        System.out.println(customer.toString() + " added.");
    }
    public List<Customer> findAll() {
       return customerRepository.findAll();
    }

}
