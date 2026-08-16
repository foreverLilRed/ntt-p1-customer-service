package com.bank.customer.mapper;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.dto.CustomerResponse;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;

import java.time.Instant;

/**
 * Mapping helpers between customer DTOs and the persistence model.
 */
public final class CustomerMapper {

    private CustomerMapper() {
    }

    /**
     * Maps a create request into a new {@link Customer} document.
     *
     * @param request create payload
     * @return new customer entity
     */
    public static Customer toEntity(CustomerRequest request) {
        Instant now = Instant.now();
        return Customer.builder()
                .documentType(request.getDocumentType())
                .documentNumber(request.getDocumentNumber())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .customerType(request.getCustomerType())
                .customerProfile(request.getCustomerProfile() == null
                        ? CustomerProfile.STANDARD
                        : request.getCustomerProfile())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * Applies update fields onto an existing customer.
     *
     * @param customer existing entity
     * @param request  update payload
     * @return mutated entity
     */
    public static Customer applyUpdate(Customer customer, CustomerRequest request) {
        customer.setDocumentType(request.getDocumentType());
        customer.setDocumentNumber(request.getDocumentNumber());
        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setCustomerType(request.getCustomerType());
        customer.setCustomerProfile(request.getCustomerProfile() == null
                ? CustomerProfile.STANDARD
                : request.getCustomerProfile());
        customer.setUpdatedAt(Instant.now());
        return customer;
    }

    /**
     * Maps a customer entity to the API response DTO.
     *
     * @param customer persistence entity
     * @return response DTO
     */
    public static CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .documentType(customer.getDocumentType())
                .documentNumber(customer.getDocumentNumber())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .customerType(customer.getCustomerType())
                .customerProfile(customer.getCustomerProfile() == null
                        ? CustomerProfile.STANDARD
                        : customer.getCustomerProfile())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
