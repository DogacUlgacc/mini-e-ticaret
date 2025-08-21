package org.turkcell.service;

import org.turkcell.entity.Customer;
import org.turkcell.repository.CustomerRepository;

import java.util.List;

public class CustomerService {


    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    public void saveCustomer(Customer customer) {
        customerRepository.save(customer);
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id);
    }

    public void deleteCustomer(Long id) {
        customerRepository.delete(id);
    }

    public List<Customer> findAll() {
       return customerRepository.findAll();
    }

}
