package com.bank.customer.service;

import com.bank.customer.exception.BusinessException;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerProfileValidatorTest {

    private final CustomerProfileValidator validator = new CustomerProfileValidator();

    @Test
    void acceptsPersonalVip() {
        assertDoesNotThrow(() -> validator.validate(CustomerType.PERSONAL, CustomerProfile.VIP));
    }

    @Test
    void acceptsBusinessPyme() {
        assertDoesNotThrow(() -> validator.validate(CustomerType.BUSINESS, CustomerProfile.PYME));
    }

    @Test
    void rejectsBusinessVip() {
        assertThrows(BusinessException.class,
                () -> validator.validate(CustomerType.BUSINESS, CustomerProfile.VIP));
    }

    @Test
    void rejectsPersonalPyme() {
        assertThrows(BusinessException.class,
                () -> validator.validate(CustomerType.PERSONAL, CustomerProfile.PYME));
    }

    @Test
    void treatsNullProfileAsStandard() {
        assertDoesNotThrow(() -> validator.validate(CustomerType.PERSONAL, null));
    }
}
