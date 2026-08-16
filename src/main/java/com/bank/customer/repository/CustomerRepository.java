package com.bank.customer.repository;

import com.bank.customer.model.Customer;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Reactive Spring Data repository for {@link Customer} documents.
 * Query methods rely on method-name derivation (no {@code @Query}).
 */
@Repository
public interface CustomerRepository extends ReactiveMongoRepository<Customer, String> {

    /**
     * Finds a customer by unique document number.
     *
     * @param documentNumber national/tax document number
     * @return matching customer or empty
     */
    Mono<Customer> findByDocumentNumber(String documentNumber);

    /**
     * Checks whether a document number is already registered.
     *
     * @param documentNumber national/tax document number
     * @return true when the document exists
     */
    Mono<Boolean> existsByDocumentNumber(String documentNumber);
}
