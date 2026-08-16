package com.bank.customer.service;

import com.bank.customer.dto.CustomerResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerCacheServiceTest {

    @Mock
    private ReactiveStringRedisTemplate redisTemplate;
    @Mock
    private ReactiveValueOperations<String, String> valueOps;

    @Test
    void getReturnsCachedCustomer() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        CustomerResponse response = CustomerResponse.builder().id("c1").fullName("Ana").build();
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("customer:c1")).thenReturn(Mono.just(mapper.writeValueAsString(response)));
        CustomerCacheService cache = new CustomerCacheService(redisTemplate, mapper);
        StepVerifier.create(cache.get("c1"))
                .expectNextMatches(item -> "Ana".equals(item.getFullName()))
                .verifyComplete();
    }
}
