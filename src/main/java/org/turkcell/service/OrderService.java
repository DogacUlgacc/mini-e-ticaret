package org.turkcell.service;


import org.turkcell.entity.Customer;
import org.turkcell.entity.Order;
import org.turkcell.entity.OrderItem;
import org.turkcell.entity.Product;
import org.turkcell.repository.CustomerRepository;
import org.turkcell.repository.OrderRepository;
import org.turkcell.repository.ProductRepository;

import java.util.List;

public class OrderService {
    private static long orderItemIdCounter = 1;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    public Order createOrder(Long customerId, List<OrderItem> items) {
        Customer customer = customerRepository.findById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found! ID=" + customerId);
        }

        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found! ID=" + item.getProductId());
            }
            if (product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock for product: " + product.getName());
            }
        }

        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProductId());

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);

            item.setPrice(product.getPrice());

            item.setId(orderItemIdCounter++);
        }
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setItems(items);
        order.calculateTotalPrice();


        orderRepository.save(order);

        return order;
    }
}
