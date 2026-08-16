package com.bank.customer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Customer aggregate stored in the customers MongoDB database.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customers")
public class Customer {

    @Id
    private String id;

    private String documentType;

    @Indexed(unique = true)
    private String documentNumber;

    private String fullName;

    private String email;

    private String phone;

    private CustomerType customerType;

    private CustomerProfile customerProfile;

    private Instant createdAt;

    private Instant updatedAt;
}
