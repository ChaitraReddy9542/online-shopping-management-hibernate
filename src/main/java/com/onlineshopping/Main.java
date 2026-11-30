package com.onlineshopping;

import com.onlineshopping.entity.Customer;
import com.onlineshopping.entity.CustomerAddress;
import com.onlineshopping.entity.CustomerProfile;
import com.onlineshopping.entity.Orders;
import com.onlineshopping.entity.Payment;
import com.onlineshopping.entity.Product;
import com.onlineshopping.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Function;

/**
 * Entry point to demonstrate Create, Read, Update, and Delete (CRUD) operations
 * on Online Shopping Management entities via Hibernate.
 */
public class Main {

    private record CreatedIds(Long customerId, Long orderId, Long workAddressId) {
    }

    public static void main(String[] args) {
        try {
            CreatedIds ids = createSampleData();
            if (ids == null) {
                return;
            }

            readCustomerDetails(ids.customerId(), "After CREATE - Fetched from online_shopping_db:");

            updateOrderStatus(ids.orderId(), "SHIPPED");
            deleteCustomerAddress(ids.customerId(), ids.workAddressId());

            readCustomerDetails(ids.customerId(), "After UPDATE & DELETE - Fetched from online_shopping_db:");
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static CreatedIds createSampleData() {
        String runId = String.valueOf(System.currentTimeMillis());

        return executeInTransaction(session -> {
            Product mouse = new Product(
                    "Wireless Mouse",
                    new BigDecimal("1299.00"),
                    50
            );
            Product keyboard = new Product(
                    "Mechanical Keyboard",
                    new BigDecimal("3499.00"),
                    25
            );
            session.persist(mouse);
            session.persist(keyboard);

            Customer customer = new Customer(
                    "Aarav Sharma",
                    "aarav." + runId + "@example.com",
                    "+91-9876543210"
            );

            CustomerProfile profile = new CustomerProfile(
                    LocalDate.of(1998, 5, 14),
                    "Male",
                    "Gold"
            );
            customer.setProfile(profile);

            CustomerAddress homeAddress = new CustomerAddress(
                    "42 MG Road",
                    "Bengaluru",
                    "Karnataka",
                    "560001"
            );
            CustomerAddress workAddress = new CustomerAddress(
                    "108 Outer Ring Road",
                    "Bengaluru",
                    "Karnataka",
                    "560103"
            );
            customer.addAddress(homeAddress);
            customer.addAddress(workAddress);

            BigDecimal orderTotal = mouse.getPrice().add(keyboard.getPrice());
            Orders order = new Orders(
                    LocalDateTime.now(),
                    orderTotal,
                    "CONFIRMED"
            );
            order.addProduct(mouse);
            order.addProduct(keyboard);

            Payment payment = new Payment(
                    LocalDateTime.now(),
                    "UPI",
                    orderTotal
            );
            order.setPayment(payment);
            customer.addOrder(order);

            session.persist(customer);
            session.flush();

            CreatedIds ids = new CreatedIds(
                    customer.getCustomerId(),
                    order.getOrderId(),
                    workAddress.getAddressId()
            );
            System.out.println("CREATE: Persisted sample data. Customer ID: " + ids.customerId()
                    + ", Order ID: " + ids.orderId()
                    + ", Work Address ID: " + ids.workAddressId());
            return ids;
        });
    }

    private static void readCustomerDetails(Long customerId, String heading) {
        executeInTransaction(session -> {
            Customer fetched = session.find(Customer.class, customerId);
            if (fetched == null) {
                System.out.println("\nREAD: No customer found for ID: " + customerId);
                return null;
            }
            System.out.println("\n" + heading);
            System.out.println("Customer: " + fetched);
            System.out.println("Profile: " + fetched.getProfile());
            System.out.println("Addresses: " + fetched.getAddresses());
            for (Orders o : fetched.getOrders()) {
                System.out.println("Order: " + o);
                System.out.println("Products: " + o.getProducts());
                System.out.println("Payment: " + o.getPayment());
            }
            return null;
        });
    }

    private static void updateOrderStatus(Long orderId, String newStatus) {
        executeInTransaction(session -> {
            Orders order = session.find(Orders.class, orderId);
            if (order == null) {
                System.out.println("\nUPDATE: Order not found for ID: " + orderId);
                return null;
            }
            String previousStatus = order.getOrderStatus();
            order.setOrderStatus(newStatus);
            System.out.println("\nUPDATE: Order ID " + orderId + " status changed from '"
                    + previousStatus + "' to '" + order.getOrderStatus() + "'");
            return null;
        });
    }

    private static void deleteCustomerAddress(Long customerId, Long addressId) {
        executeInTransaction(session -> {
            Customer customer = session.find(Customer.class, customerId);
            if (customer == null) {
                System.out.println("\nDELETE: Customer not found for ID: " + customerId);
                return null;
            }
            CustomerAddress targetAddress = customer.getAddresses().stream()
                    .filter(addr -> addr.getAddressId().equals(addressId))
                    .findFirst()
                    .orElse(null);
            if (targetAddress == null) {
                System.out.println("\nDELETE: Address not found for ID: " + addressId);
                return null;
            }
            // Triggers orphanRemoval=true on Customer.addresses to delete the row in customer_addresses.
            customer.removeAddress(targetAddress);
            System.out.println("\nDELETE: Removed address ID " + addressId + " (" + targetAddress.getStreet() + ")");
            return null;
        });
    }

    private static <T> T executeInTransaction(Function<Session, T> action) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            T result = action.apply(session);
            tx.commit();
            return result;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
            return null;
        }
    }
}
