package com.bank.customer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Master catalog of identification document types, accelerated with Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    static final String KEY = "catalog:document-types";
    private static final Duration TTL = Duration.ofHours(24);
    private static final List<String> DEFAULT_TYPES = List.of("DNI", "CEX", "PASSPORT", "RUC");

    private final ReactiveStringRedisTemplate redisTemplate;

    /**
     * Returns document types from cache or the built-in master list.
     *
     * @return document types
     */
    public Mono<List<String>> documentTypes() {
        return redisTemplate.opsForValue().get(KEY)
                .map(this::split)
                .switchIfEmpty(Mono.defer(this::seed))
                .onErrorResume(error -> {
                    log.warn("Redis catalog miss, using defaults: {}", error.getMessage());
                    return Mono.just(DEFAULT_TYPES);
                });
    }

    private Mono<List<String>> seed() {
        String joined = String.join(",", DEFAULT_TYPES);
        return redisTemplate.opsForValue().set(KEY, joined, TTL)
                .thenReturn(DEFAULT_TYPES)
                .onErrorReturn(DEFAULT_TYPES);
    }

    private List<String> split(String value) {
        return Stream.of(value.split(",")).map(String::trim).collect(Collectors.toList());
    }
}
