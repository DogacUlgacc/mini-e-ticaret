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
            System.out.println("Customer not found!");
        }

        // 2. Stok kontrol ve item fiyatlarını set et
        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProductId());
            if (product == null) {
                System.out.println("Product not found! ID=" + item.getProductId());
            }
            if (product.getStock() < item.getQuantity()) {
                System.out.println("Not enough stock for product: " + product.getName());
            }

            // stoktan düş
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product); // stok güncelle

            // item fiyatını belirle (ürün fiyatını kullan)
            item.setPrice(product.getPrice());
        }

        // 3. Order oluştur
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setItems(items);

        // totalPrice hesaplamayı entity metoduna bırak
        order.calculateTotalPrice();

        // 4. Kaydet
        orderRepository.save(order);

        return order;
    }

}
