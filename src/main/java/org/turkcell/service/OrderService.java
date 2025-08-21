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
        // 1. Müşteri kontrolü
        Customer customer = customerRepository.findById(customerId);
        if (customer == null) {
            System.out.println("Müşteri bulunamadı! ID=" + customerId);
            return null;
        }

        // 2. Ürün ve stok doğrulaması (ön kontrol)
        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProductId());
            if (product == null) {
                System.out.println("Ürün bulunamadı! ID=" + item.getProductId());
                return null;
            }
            if (item.getQuantity() <= 0) {
                System.out.println("Geçersiz adet: " + item.getQuantity());
                return null;
            }
            if (product.getStock() < item.getQuantity()) {
                System.out.println("Yetersiz stok: " + product.getName() + ", mevcut: " + product.getStock());
                return null;
            }
        }

        // 3. Stoku düş ve item fiyatlarını belirle
        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProductId());
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product); // stok güncelle
            item.setPrice(product.getPrice());
        }

        // 4. Siparişi oluştur
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setItems(items);
        order.calculateTotalPrice();
        orderRepository.save(order);
        return order;
    }

}
