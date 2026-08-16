package com.bank.customer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private ReactiveStringRedisTemplate redisTemplate;
    @Mock
    private ReactiveValueOperations<String, String> valueOps;

    @Test
    void documentTypesReadsCache() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(CatalogService.KEY)).thenReturn(Mono.just("DNI,CEX"));
        CatalogService service = new CatalogService(redisTemplate);
        StepVerifier.create(service.documentTypes())
                .expectNext(List.of("DNI", "CEX"))
                .verifyComplete();
    }

    @Test
    void documentTypesSeedsWhenEmpty() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(CatalogService.KEY)).thenReturn(Mono.empty());
        when(valueOps.set(eq(CatalogService.KEY), any(), any(Duration.class))).thenReturn(Mono.just(true));
        CatalogService service = new CatalogService(redisTemplate);
        StepVerifier.create(service.documentTypes())
                .expectNext(List.of("DNI", "CEX", "PASSPORT", "RUC"))
                .verifyComplete();
    }
}
