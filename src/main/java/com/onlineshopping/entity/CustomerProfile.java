package com.onlineshopping.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Stores extended profile details for a {@link Customer}.
 */
@Entity
@Table(name = "customer_profiles")
public class CustomerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    private Long profileId;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 20)
    private String gender;

    @Column(name = "membership_type", length = 30)
    private String membershipType;

    @OneToOne(mappedBy = "profile")
    private Customer customer;

    public CustomerProfile() {
    }

    public CustomerProfile(LocalDate dateOfBirth, String gender, String membershipType) {
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.membershipType = membershipType;
    }

    public Long getProfileId() {
        return profileId;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String toString() {
        return "CustomerProfile{profileId=" + profileId + ", dateOfBirth=" + dateOfBirth
                + ", gender='" + gender + "', membershipType='" + membershipType + "'}";
    }
}
