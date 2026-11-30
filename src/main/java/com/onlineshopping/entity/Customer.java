package com.onlineshopping.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer in the online shopping system.
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "profile_id", unique = true)
    private CustomerProfile profile;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerAddress> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Orders> orders = new ArrayList<>();

    public Customer() {
    }

    public Customer(String customerName, String email, String phoneNumber) {
        this.customerName = customerName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public CustomerProfile getProfile() {
        return profile;
    }

    public void setProfile(CustomerProfile profile) {
        this.profile = profile;
        if (profile != null && profile.getCustomer() != this) {
            profile.setCustomer(this);
        }
    }

    public List<CustomerAddress> getAddresses() {
        return addresses;
    }

    public void addAddress(CustomerAddress address) {
        if (address != null) {
            addresses.add(address);
            address.setCustomer(this);
        }
    }

    public void removeAddress(CustomerAddress address) {
        if (address != null && addresses.remove(address)) {
            address.setCustomer(null);
        }
    }

    public List<Orders> getOrders() {
        return orders;
    }

    public void addOrder(Orders order) {
        if (order != null) {
            orders.add(order);
            order.setCustomer(this);
        }
    }

    public void removeOrder(Orders order) {
        if (order != null && orders.remove(order)) {
            order.setCustomer(null);
        }
    }

    @Override
    public String toString() {
        return "Customer{customerId=" + customerId + ", customerName='" + customerName
                + "', email='" + email + "', phoneNumber='" + phoneNumber + "'}";
    }
}
