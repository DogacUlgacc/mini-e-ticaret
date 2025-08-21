package org.turkcell;

import org.turkcell.entity.Customer;
import org.turkcell.entity.Product;
import org.turkcell.entity.Order;
import org.turkcell.entity.OrderItem;
import org.turkcell.repository.CustomerRepository;
import org.turkcell.repository.OrderRepository;
import org.turkcell.repository.ProductRepository;
import org.turkcell.service.CustomerService;
import org.turkcell.service.OrderService;
import org.turkcell.service.ProductService;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Repositories
        CustomerRepository customerRepository = new CustomerRepository();
        ProductRepository productRepository = new ProductRepository();
        OrderRepository orderRepository = new OrderRepository();

        // Services
        CustomerService customerService = new CustomerService(customerRepository);
        ProductService productService = new ProductService(productRepository);
        OrderService orderService = new OrderService(orderRepository, productRepository, customerRepository);

        // 1) CustomerService ile müşteri ekle
        Customer customer = new Customer(null, "Ali Veli", "ali.veli@example.com", "+90 555 111 2233");
        customerService.createCustomer(customer);
        System.out.println("Current customers: " + customerService.findAll());

        // 2) ProductService ile ürün ekle
        Product laptop = new Product(null, "Laptop", 15000.0, 10);
        Product mouse = new Product(null, "Mouse", 250.0, 50);
        productService.addProduct(laptop);
        productService.addProduct(mouse);
        System.out.println(productService.checkStock(laptop.getId()));
        System.out.println(productService.checkStock(mouse.getId()));

        // 3) OrderService ile müşteri için ürün siparişi oluştur
        OrderItem laptopItem = new OrderItem();
        laptopItem.setProductId(laptop.getId());
        laptopItem.setQuantity(2);

        OrderItem mouseItem = new OrderItem();
        mouseItem.setProductId(mouse.getId());
        mouseItem.setQuantity(3);

        List<OrderItem> orderItems = Arrays.asList(laptopItem, mouseItem);
        Order order = orderService.createOrder(customer.getId(), orderItems);
        System.out.println("Created order: " + order);

        // 4) Tüm işlemler console çıktısı ile görülebilir (stok güncel durumu)
        System.out.println("After order -> " + productService.checkStock(laptop.getId()));
        System.out.println("After order -> " + productService.checkStock(mouse.getId()));
    }
}