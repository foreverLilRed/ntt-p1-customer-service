package com.bank.customer.service;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.dto.CustomerResponse;
import com.bank.customer.exception.BusinessException;
import com.bank.customer.mapper.CustomerMapper;
import com.bank.customer.model.Customer;
import com.bank.customer.repository.CustomerRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;

/**
 * Application service exposing customer use cases with RxJava types.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerProfileValidator customerProfileValidator;
    private final CustomerCacheService customerCacheService;

    /**
     * Creates a new customer after validating document uniqueness.
     *
     * @param request create payload
     * @return created customer
     */
    public Single<CustomerResponse> create(CustomerRequest request) {
        log.info("Creating customer with documentNumber={}", request.getDocumentNumber());
        customerProfileValidator.validate(request.getCustomerType(), request.getCustomerProfile());
        return RxJava3Adapter.monoToSingle(
                customerRepository.existsByDocumentNumber(request.getDocumentNumber())
                        .flatMap(exists -> {
                            if (Boolean.TRUE.equals(exists)) {
                                return reactor.core.publisher.Mono.error(
                                        new BusinessException("Document number already registered", HttpStatus.CONFLICT));
                            }
                            Customer entity = CustomerMapper.toEntity(request);
                            return customerRepository.save(entity);
                        })
                        .map(CustomerMapper::toResponse)
        );
    }

    /**
     * Returns all customers.
     *
     * @return stream of customers
     */
    public Observable<CustomerResponse> findAll() {
        log.debug("Listing all customers");
        return RxJava3Adapter.fluxToObservable(
                customerRepository.findAll().map(CustomerMapper::toResponse)
        );
    }

    /**
     * Finds a customer by identifier.
     *
     * @param id customer id
     * @return matching customer
     */
    public Single<CustomerResponse> findById(String id) {
        log.debug("Finding customer id={}", id);
        return RxJava3Adapter.monoToSingle(
                customerCacheService.get(id)
                        .switchIfEmpty(customerRepository.findById(id)
                                .switchIfEmpty(reactor.core.publisher.Mono.error(
                                        new BusinessException("Customer not found", HttpStatus.NOT_FOUND)))
                                .map(CustomerMapper::toResponse)
                                .flatMap(response -> customerCacheService.put(response).thenReturn(response)))
        );
    }

    /**
     * Updates an existing customer.
     *
     * @param id      customer id
     * @param request update payload
     * @return updated customer
     */
    public Single<CustomerResponse> update(String id, CustomerRequest request) {
        log.info("Updating customer id={}", id);
        customerProfileValidator.validate(request.getCustomerType(), request.getCustomerProfile());
        return RxJava3Adapter.monoToSingle(
                customerRepository.findById(id)
                        .switchIfEmpty(reactor.core.publisher.Mono.error(
                                new BusinessException("Customer not found", HttpStatus.NOT_FOUND)))
                        .flatMap(existing -> customerRepository.findByDocumentNumber(request.getDocumentNumber())
                                .flatMap(other -> {
                                    if (!other.getId().equals(id)) {
                                        return reactor.core.publisher.Mono.error(
                                                new BusinessException("Document number already registered", HttpStatus.CONFLICT));
                                    }
                                    return reactor.core.publisher.Mono.just(existing);
                                })
                                .switchIfEmpty(reactor.core.publisher.Mono.just(existing)))
                        .map(existing -> CustomerMapper.applyUpdate(existing, request))
                        .flatMap(customerRepository::save)
                        .map(CustomerMapper::toResponse)
                        .flatMap(response -> customerCacheService.evict(id).thenReturn(response))
        );
    }

    /**
     * Deletes a customer by identifier.
     *
     * @param id customer id
     * @return completion signal
     */
    public Completable delete(String id) {
        log.info("Deleting customer id={}", id);
        return RxJava3Adapter.monoToCompletable(
                customerRepository.findById(id)
                        .switchIfEmpty(reactor.core.publisher.Mono.error(
                                new BusinessException("Customer not found", HttpStatus.NOT_FOUND)))
                        .flatMap(customer -> customerRepository.deleteById(id).thenReturn(true))
                        .flatMap(ignored -> customerCacheService.evict(id).thenReturn(true))
                        .then()
        );
    }
}
