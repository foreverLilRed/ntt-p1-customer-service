package com.bank.customer.service;

import com.bank.customer.dto.CustomerResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Caches customer lookups in Redis. Fail-open if Redis is unavailable.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerCacheService {

    static final String KEY_PREFIX = "customer:";
    private static final Duration TTL = Duration.ofMinutes(10);

    private final ReactiveStringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Reads a cached customer.
     *
     * @param id customer id
     * @return cached value or empty
     */
    public Mono<CustomerResponse> get(String id) {
        return redisTemplate.opsForValue().get(KEY_PREFIX + id)
                .flatMap(json -> {
                    try {
                        return Mono.just(objectMapper.readValue(json, CustomerResponse.class));
                    } catch (JsonProcessingException ex) {
                        return Mono.empty();
                    }
                })
                .onErrorResume(error -> {
                    log.warn("Redis get failed for customer {}: {}", id, error.getMessage());
                    return Mono.empty();
                });
    }

    /**
     * Stores a customer projection.
     *
     * @param response customer
     * @return completion
     */
    public Mono<Void> put(CustomerResponse response) {
        try {
            String json = objectMapper.writeValueAsString(response);
            return redisTemplate.opsForValue()
                    .set(KEY_PREFIX + response.getId(), json, TTL)
                    .then()
                    .onErrorResume(error -> {
                        log.warn("Redis put failed: {}", error.getMessage());
                        return Mono.empty();
                    });
        } catch (JsonProcessingException ex) {
            return Mono.empty();
        }
    }

    /**
     * Evicts a customer from cache.
     *
     * @param id customer id
     * @return completion
     */
    public Mono<Void> evict(String id) {
        return redisTemplate.delete(KEY_PREFIX + id)
                .then()
                .onErrorResume(error -> {
                    log.warn("Redis evict failed: {}", error.getMessage());
                    return Mono.empty();
                });
    }
}
