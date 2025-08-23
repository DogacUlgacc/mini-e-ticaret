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

import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Repositories
        CustomerRepository customerRepository = new CustomerRepository();
        ProductRepository productRepository = new ProductRepository();
        OrderRepository orderRepository = new OrderRepository();

        // Services
        CustomerService customerService = new CustomerService(customerRepository);
        ProductService productService = new ProductService(productRepository);
        OrderService orderService = new OrderService(orderRepository, productRepository, customerRepository);

        while (true) {
            System.out.println("\n===== Mini E-Ticaret Sistemi =====");
            System.out.println("1 - Müşteri Ekle");
            System.out.println("2 - Ürün Ekle");
            System.out.println("3 - Sipariş Oluştur");
            System.out.println("4 - Müşterileri Listele");
            System.out.println("5 - Ürünleri Listele");
            System.out.println("6 - Müşteri sil");
            System.out.println("7 - Ürün sil");
            System.out.println("8 - Çıkış");
            System.out.print("Seçiminiz: ");

            int processId = readInt(scanner, "Lütfen geçerli bir sayı giriniz: ");

            switch (processId) {
                case 1:
                    System.out.print("Müşteri adı soyadı: ");
                    String name = scanner.nextLine();
                    System.out.print("E-posta: ");
                    String email = scanner.nextLine();
                    System.out.print("Telefon: ");
                    String phone = scanner.nextLine();
                    Customer customer = new Customer(null, name, email, phone);
                    customerService.saveCustomer(customer);
                    System.out.println("Müşteri eklendi: " + customer);
                    break;

                case 2:
                    System.out.print("Ürün adı: ");
                    String productName = scanner.nextLine();
                    System.out.print("Fiyat: ");
                    double price = readDouble(scanner);
                    System.out.print("Stok: ");
                    int stock = readInt(scanner, "Lütfen geçerli bir stok değeri giriniz: ");
                    Product product = new Product(null, productName, price, stock);
                    productService.saveProduct(product);
                    System.out.println(" Ürün eklendi: " + product);
                    break;

                case 3:
                    if (customerService.findAll().isEmpty() || productService.findAll().isEmpty()) {
                        System.out.println("Sipariş için en az bir müşteri ve bir ürün olmalı.");
                        break;
                    }

                    System.out.println("Müşteriler:");
                    customerService.findAll().forEach(c -> System.out.println(c.getId() + " - " + c.getName()));
                    System.out.print("Sipariş için müşteri ID: ");
                    Long customerId = readLong(scanner, "Lütfen geçerli bir müşteri ID giriniz: ");

                    List<OrderItem> orderItems = new ArrayList<>();
                    Map<Long, Integer> productQuantityMap = new HashMap<>();

                    while (true) {
                        System.out.println("Ürünler:");
                        productService.findAll().forEach(p ->
                                System.out.println(p.getId() + " - " + p.getName() + " (Stok: " + p.getStock() + ")")
                        );
                        System.out.print("Ürün ID (bitirmek için 0): ");
                        long productId = readLong(scanner, "Lütfen geçerli bir ürün ID giriniz: ");
                        if (productId == 0) break;

                        Product selectedProduct = productService.findById(productId);
                        if (selectedProduct == null) {
                            System.out.println("Geçersiz ürün ID.");
                            continue;
                        }

                        System.out.print("Adet: ");
                        int quantity = readInt(scanner, "Lütfen geçerli bir adet giriniz: ");

                        int existingQuantity = productQuantityMap.getOrDefault(productId, 0);
                        int newTotalQuantity = existingQuantity + quantity;

                        if (newTotalQuantity > selectedProduct.getStock()) {
                            System.out.println("Yetersiz stok! Mevcut stok: " + selectedProduct.getStock() +
                                    ", İstediğiniz toplam: " + newTotalQuantity);
                            continue;
                        }

                        OrderItem item = new OrderItem();
                        item.setProductId(productId);
                        item.setQuantity(quantity);
                        orderItems.add(item);

                        productQuantityMap.put(productId, newTotalQuantity);

                        System.out.println("Ürün eklendi: " + selectedProduct.getName() + " (" + quantity + " adet)");
                    }

                    if (!orderItems.isEmpty()) {
                        Order order = orderService.createOrder(customerId, orderItems);
                        System.out.println("Sipariş oluşturuldu: " + order);
                        System.out.println("Güncel stok durumu:");
                        productService.findAll().forEach(p ->
                                System.out.println(p.getName() + " -> " + productService.checkStock(p.getId()))
                        );
                    } else {
                        System.out.println("Sipariş için ürün seçilmedi.");
                    }
                    break;

                case 4:
                    System.out.println("Müşteriler:");
                    customerService.findAll().forEach(System.out::println);
                    break;

                case 5:
                    System.out.println("Ürünler:");
                    productService.findAll().forEach(System.out::println);
                    break;

                case 6:
                    System.out.println("Silinecek müşterinin ID'sini giriniz: ");
                    long customerIdforDelete = scanner.nextLong();
                    customerRepository.delete(customerIdforDelete);
                    break;
                case 7:
                    System.out.println("Silinecek ürünün ID'sini giriniz: ");
                    long producutIdForDelete = scanner.nextLong();
                    productRepository.delete(producutIdForDelete);
                    break;
                case 8:
                    System.out.println("Çıkış yapılıyor...");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Geçersiz seçim, tekrar deneyin.");
            }
        }
    }

    private static int readInt(Scanner scanner, String errorMessage) {
        while (!scanner.hasNextInt()) {
            System.out.println(errorMessage);
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private static long readLong(Scanner scanner, String errorMessage) {
        while (!scanner.hasNextLong()) {
            System.out.println(errorMessage);
            scanner.next();
        }
        long value = scanner.nextLong();
        scanner.nextLine();
        return value;
    }

    private static double readDouble(Scanner scanner) {
        while (!scanner.hasNextDouble()) {
            System.out.println("Lütfen geçerli bir fiyat giriniz: ");
            scanner.next();
        }
        double value = scanner.nextDouble();
        scanner.nextLine();
        return value;
    }
}