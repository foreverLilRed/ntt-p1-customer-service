package com.bank.customer.service;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.exception.BusinessException;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.repository.CustomerRepository;
import io.reactivex.rxjava3.observers.TestObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private CustomerCacheService customerCacheService;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerRepository, new CustomerProfileValidator(), customerCacheService);
    }

    @Test
    void rejectsBusinessVip() {
        CustomerRequest request = baseRequest()
                .customerType(CustomerType.BUSINESS)
                .customerProfile(CustomerProfile.VIP)
                .build();
        assertThrows(BusinessException.class, () -> customerService.create(request));
    }

    @Test
    void rejectsPersonalPyme() {
        CustomerRequest request = baseRequest()
                .customerType(CustomerType.PERSONAL)
                .customerProfile(CustomerProfile.PYME)
                .build();
        assertThrows(BusinessException.class, () -> customerService.create(request));
    }

    @Test
    void createsPersonalVip() {
        CustomerRequest request = baseRequest()
                .customerProfile(CustomerProfile.VIP)
                .build();
        when(customerRepository.existsByDocumentNumber("123")).thenReturn(Mono.just(false));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId("c1");
            return Mono.just(customer);
        });
        TestObserver<com.bank.customer.dto.CustomerResponse> observer = customerService.create(request).test();
        observer.assertComplete();
        observer.assertValue(response -> response.getCustomerProfile() == CustomerProfile.VIP);
    }

    @Test
    void createsBusinessPyme() {
        CustomerRequest request = baseRequest()
                .customerType(CustomerType.BUSINESS)
                .customerProfile(CustomerProfile.PYME)
                .build();
        when(customerRepository.existsByDocumentNumber("123")).thenReturn(Mono.just(false));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId("c2");
            return Mono.just(customer);
        });
        TestObserver<com.bank.customer.dto.CustomerResponse> observer = customerService.create(request).test();
        observer.assertComplete();
        observer.assertValue(response -> response.getCustomerProfile() == CustomerProfile.PYME);
    }

    @Test
    void updateRejectsInvalidProfile() {
        CustomerRequest request = baseRequest()
                .customerType(CustomerType.BUSINESS)
                .customerProfile(CustomerProfile.VIP)
                .build();
        assertThrows(BusinessException.class, () -> customerService.update("c1", request));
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
