package com.farmacia.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuração de Rate Limiting usando Bucket4j
 * Limita requisições por IP para prevenir ataques de força bruta
 */
@Configuration
public class RateLimitConfig {
    
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();
    
    // Limite padrão: 100 requisições por minuto
    private static final int DEFAULT_LIMIT = 100;
    
    // Limite para endpoints sensíveis: 10 requisições por minuto
    private static final int SENSITIVE_LIMIT = 10;
    
    public Bucket resolveBucket(String key) {
        return cache.computeIfAbsent(key, k -> createNewBucket(DEFAULT_LIMIT));
    }
    
    public Bucket resolveBucketSensitive(String key) {
        return cache.computeIfAbsent(key + "_sensitive", k -> createNewBucket(SENSITIVE_LIMIT));
    }
    
    private Bucket createNewBucket(int limit) {
        Bandwidth limitBandwidth = Bandwidth.builder()
                .capacity(limit)
                .refillIntervally(limit, Duration.ofMinutes(1))
                .build();
        return Bucket.builder()
                .addLimit(limitBandwidth)
                .build();
    }
}

