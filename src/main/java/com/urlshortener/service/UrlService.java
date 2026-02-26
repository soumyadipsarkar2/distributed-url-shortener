package com.urlshortener.service;

import com.urlshortener.entity.UrlMapping;
import com.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class UrlService {

    private final UrlRepository urlRepository;
    private final StringRedisTemplate redisTemplate;
    
    private static final String BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int CODE_LENGTH = 7;
    private static final String CACHE_PREFIX = "url:";
    private static final String RATE_LIMIT_PREFIX = "rate:";
    private static final int MAX_REQUESTS_PER_MINUTE = 100;
    
    private final Random random = new Random();

    @Transactional
    public String shortenUrl(String originalUrl, String clientIp) {
        checkRateLimit(clientIp);

        // Check if already shortened (idempotency)
        Optional<UrlMapping> existing = urlRepository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            return existing.get().getShortCode();
        }

        String shortCode;
        while (true) {
            shortCode = generateBase62Code();
            if (urlRepository.findByShortCode(shortCode).isEmpty()) {
                break; // Unique code found
            }
        }

        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .createdAt(LocalDateTime.now())
                .build();

        urlRepository.save(mapping);
        redisTemplate.opsForValue().set(CACHE_PREFIX + shortCode, originalUrl, 24, TimeUnit.HOURS);

        return shortCode;
    }

    public String resolveUrl(String shortCode) {
        String cachedUrl = redisTemplate.opsForValue().get(CACHE_PREFIX + shortCode);
        if (cachedUrl != null) {
            return cachedUrl;
        }

        UrlMapping mapping = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("URL not found for code: " + shortCode));

        redisTemplate.opsForValue().set(CACHE_PREFIX + shortCode, mapping.getOriginalUrl(), 24, TimeUnit.HOURS);
        return mapping.getOriginalUrl();
    }

    private void checkRateLimit(String clientIp) {
        String key = RATE_LIMIT_PREFIX + clientIp;
        Long requests = redisTemplate.opsForValue().increment(key);
        if (requests != null && requests == 1) {
            redisTemplate.expire(key, 1, TimeUnit.MINUTES);
        }
        if (requests != null && requests > MAX_REQUESTS_PER_MINUTE) {
            throw new RuntimeException("Rate limit exceeded. Try again later.");
        }
    }

    private String generateBase62Code() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(BASE62.charAt(random.nextInt(BASE62.length())));
        }
        return sb.toString();
    }
}
