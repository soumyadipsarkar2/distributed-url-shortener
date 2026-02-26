package com.urlshortener.service;

import com.urlshortener.entity.UrlMapping;
import com.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private UrlService urlService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testShortenUrl_Success() {
        String originalUrl = "https://example.com/very/long/url";
        String ip = "192.168.1.1";

        when(valueOperations.increment(anyString())).thenReturn(1L);
        when(urlRepository.findByOriginalUrl(originalUrl)).thenReturn(Optional.empty());
        when(urlRepository.findByShortCode(anyString())).thenReturn(Optional.empty());

        String shortCode = urlService.shortenUrl(originalUrl, ip);

        assertNotNull(shortCode);
        assertEquals(7, shortCode.length());
        verify(urlRepository, times(1)).save(any(UrlMapping.class));
    }

    @Test
    void testShortenUrl_Idempotent() {
        String originalUrl = "https://example.com/very/long/url";
        String ip = "192.168.1.1";

        UrlMapping existing = new UrlMapping();
        existing.setShortCode("abc1234");
        existing.setOriginalUrl(originalUrl);

        when(valueOperations.increment(anyString())).thenReturn(1L);
        when(urlRepository.findByOriginalUrl(originalUrl)).thenReturn(Optional.of(existing));

        String shortCode = urlService.shortenUrl(originalUrl, ip);

        assertEquals("abc1234", shortCode);
        verify(urlRepository, never()).save(any(UrlMapping.class));
    }

    @Test
    void testResolveUrl_CacheHit() {
        String shortCode = "abc1234";
        String originalUrl = "https://example.com";

        when(valueOperations.get("url:" + shortCode)).thenReturn(originalUrl);

        String result = urlService.resolveUrl(shortCode);

        assertEquals(originalUrl, result);
        verify(urlRepository, never()).findByShortCode(anyString());
    }

    @Test
    void testResolveUrl_CacheMiss() {
        String shortCode = "abc1234";
        String originalUrl = "https://example.com";

        UrlMapping mapping = new UrlMapping();
        mapping.setOriginalUrl(originalUrl);

        when(valueOperations.get("url:" + shortCode)).thenReturn(null);
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.of(mapping));

        String result = urlService.resolveUrl(shortCode);

        assertEquals(originalUrl, result);
        verify(valueOperations, times(1)).set(eq("url:" + shortCode), eq(originalUrl), anyLong(), any());
    }

    @Test
    void testRateLimit_Exceeded() {
        String originalUrl = "https://example.com";
        String ip = "192.168.1.1";

        when(valueOperations.increment(anyString())).thenReturn(101L);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            urlService.shortenUrl(originalUrl, ip);
        });

        assertTrue(exception.getMessage().contains("Rate limit"));
        verify(urlRepository, never()).save(any());
    }
}
