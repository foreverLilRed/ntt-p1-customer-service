package com.bank.customer.controller;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.dto.CustomerResponse;
import com.bank.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing customer CRUD operations.
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management API")
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Creates a customer.
     *
     * @param request create payload
     * @return created customer
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create customer")
    public Single<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return customerService.create(request);
    }

    /**
     * Lists all customers.
     *
     * @return customer stream
     */
    @GetMapping
    @Operation(summary = "List customers")
    public Observable<CustomerResponse> findAll() {
        return customerService.findAll();
    }

    /**
     * Retrieves a customer by id.
     *
     * @param id customer id
     * @return customer
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get customer by id")
    public Single<CustomerResponse> findById(@PathVariable String id) {
        return customerService.findById(id);
    }

    /**
     * Updates a customer.
     *
     * @param id      customer id
     * @param request update payload
     * @return updated customer
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update customer")
    public Single<CustomerResponse> update(@PathVariable String id,
                                           @Valid @RequestBody CustomerRequest request) {
        return customerService.update(id, request);
    }

    /**
     * Deletes a customer.
     *
     * @param id customer id
     * @return completion signal
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete customer")
    public Completable delete(@PathVariable String id) {
        return customerService.delete(id);
    }
}
