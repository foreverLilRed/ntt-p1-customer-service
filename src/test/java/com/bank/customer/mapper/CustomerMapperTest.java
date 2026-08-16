package com.bank.customer.mapper;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.dto.CustomerResponse;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerMapperTest {

    @Test
    void defaultsProfileToStandardWhenNull() {
        Customer entity = CustomerMapper.toEntity(baseRequest().customerProfile(null).build());
        assertEquals(CustomerProfile.STANDARD, entity.getCustomerProfile());
    }

    @Test
    void mapsVipProfile() {
        Customer entity = CustomerMapper.toEntity(
                baseRequest().customerProfile(CustomerProfile.VIP).build());
        assertEquals(CustomerProfile.VIP, entity.getCustomerProfile());
        CustomerResponse response = CustomerMapper.toResponse(entity);
        assertEquals(CustomerProfile.VIP, response.getCustomerProfile());
    }

    @Test
    void mapsPymeProfile() {
        Customer entity = CustomerMapper.toEntity(baseRequest()
                .customerType(CustomerType.BUSINESS)
                .customerProfile(CustomerProfile.PYME)
                .build());
        assertEquals(CustomerProfile.PYME, entity.getCustomerProfile());
    }

    private CustomerRequest.CustomerRequestBuilder baseRequest() {
        return CustomerRequest.builder()
                .documentType("DNI")
                .documentNumber("123")
                .fullName("Ana")
                .email("ana@bank.test")
                .phone("999")
                .customerType(CustomerType.PERSONAL);
    }
}
