package com.bank.customer.dto;

import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Response representation of a customer resource.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

    private String id;
    private String documentType;
    private String documentNumber;
    private String fullName;
    private String email;
    private String phone;
    private CustomerType customerType;
    private CustomerProfile customerProfile;
    private Instant createdAt;
    private Instant updatedAt;
}
