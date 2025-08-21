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
import java.util.Scanner;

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

        // Interactive console application
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Seçiminiz: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addCustomerFlow(scanner, customerService);
                    break;
                case "2":
                    addProductFlow(scanner, productService);
                    break;
                case "3":
                    createOrderFlow(scanner, customerService, productService, orderService, productRepository);
                    break;
                case "4":
                    System.out.println("Müşteriler: " + customerService.findAll());
                    break;
                case "5":
                    System.out.println("Ürünler: " + productRepository.findAll());
                    break;
                case "6":
                    System.out.println("Siparişler: " + orderRepository.findAll());
                    break;
                case "0":
                    running = false;
                    System.out.println("Çıkılıyor. Hoşça kalın!");
                    break;
                default:
                    System.out.println("Geçersiz seçim. Lütfen tekrar deneyin.");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("=== E-Ticaret Konsol Uygulaması ===");
        System.out.println("1) Müşteri ekle");
        System.out.println("2) Ürün ekle");
        System.out.println("3) Sipariş oluştur");
        System.out.println("4) Müşterileri listele");
        System.out.println("5) Ürünleri listele");
        System.out.println("6) Siparişleri listele");
        System.out.println("0) Çıkış");
    }

    private static void addCustomerFlow(Scanner scanner, CustomerService customerService) {
        System.out.println("-- Müşteri Ekle --");
        System.out.print("Ad Soyad: ");
        String name = scanner.nextLine().trim();
        System.out.print("E-posta: ");
        String email = scanner.nextLine().trim();
        System.out.print("Telefon: ");
        String phone = scanner.nextLine().trim();

        Customer customer = new Customer(null, name, email, phone);
        customerService.createCustomer(customer);
        System.out.println("Müşteri eklendi. ID=" + customer.getId());
    }

    private static void addProductFlow(Scanner scanner, ProductService productService) {
        System.out.println("-- Ürün Ekle --");
        System.out.print("Ürün adı: ");
        String name = scanner.nextLine().trim();
        double price = readDouble(scanner, "Fiyat: ");
        int stock = readInt(scanner, "Stok: ");

        Product product = new Product(null, name, price, stock);
        productService.addProduct(product);
        System.out.println("Ürün eklendi. ID=" + product.getId());
        System.out.println(productService.checkStock(product.getId()));
    }

    private static void createOrderFlow(Scanner scanner,
                                        CustomerService customerService,
                                        ProductService productService,
                                        OrderService orderService,
                                        ProductRepository productRepository) {
        System.out.println("-- Sipariş Oluştur --");

        System.out.println("Mevcut müşteriler: " + customerService.findAll());
        Long customerId = readLong(scanner, "Müşteri ID: ");

        int itemCount = readInt(scanner, "Kaç farklı ürün eklenecek?: ");
        newLineIfPending(scanner);

        List<OrderItem> items = new java.util.ArrayList<>();
        for (int i = 1; i <= itemCount; i++) {
            System.out.println("#" + i + ") Ürün bilgileri");
            Long productId;
            while (true) {
                System.out.println("Mevcut ürünler: " + productRepository.findAll());
                productId = readLong(scanner, "Ürün ID: ");
                Product p = productRepository.findById(productId);
                if (p == null) {
                    System.out.println("Geçersiz ürün ID. Lütfen tekrar deneyin.");
                    continue;
                }
                int quantity;
                while (true) {
                    quantity = readInt(scanner, "Adet: ");
                    if (quantity <= 0) {
                        System.out.println("Adet 1 veya daha büyük olmalı.");
                        continue;
                    }
                    if (p.getStock() < quantity) {
                        System.out.println("Yetersiz stok. Mevcut: " + p.getStock());
                        continue;
                    }
                    break;
                }

                OrderItem item = new OrderItem();
                item.setProductId(productId);
                item.setQuantity(quantity);
                items.add(item);
                break;
            }
        }

        Order order = orderService.createOrder(customerId, items);
        if (order != null) {
            System.out.println("Sipariş oluşturuldu: " + order);
            for (OrderItem item : items) {
                System.out.println(productService.checkStock(item.getProductId()));
            }
        } else {
            System.out.println("Sipariş oluşturulamadı. Lütfen girdilerinizi kontrol edin.");
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz sayı. Lütfen tekrar deneyin.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz tam sayı. Lütfen tekrar deneyin.");
            }
        }
    }

    private static Long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz ID. Lütfen tekrar deneyin.");
            }
        }
    }

    private static void newLineIfPending(Scanner scanner) {
        // no-op helper kept for potential buffered reads
    }
}