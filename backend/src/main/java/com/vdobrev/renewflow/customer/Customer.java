package com.vdobrev.renewflow.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerNumber;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String email;

    private boolean hasUnpaidBalance;

    @Enumerated(EnumType.STRING)
    private CustomerSegment segment;

    private Instant createdAt;

    protected Customer() {
    }

    public Long getId() {
        return id;
    }

    public String getCustomerNumber() {
        return customerNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public boolean hasUnpaidBalance() {
        return hasUnpaidBalance;
    }

    public CustomerSegment getSegment() {
        return segment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
