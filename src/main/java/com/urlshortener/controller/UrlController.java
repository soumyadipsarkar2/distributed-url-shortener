package com.urlshortener.controller;

import com.urlshortener.service.AnalyticsProducer;
import com.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private final AnalyticsProducer analyticsProducer;

    @Value("${app.base-url}")
    private String baseUrl;

    @PostMapping("/api/v1/shorten")
    public ResponseEntity<ShortenResponse> shortenUrl(@RequestBody ShortenRequest request, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        String shortCode = urlService.shortenUrl(request.getOriginalUrl(), clientIp);
        String shortUrl = baseUrl + "/" + shortCode;
        return ResponseEntity.ok(new ShortenResponse(shortUrl));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        String originalUrl = urlService.resolveUrl(shortCode);
        
        // Dispatch analytics event async
        analyticsProducer.publishClickEvent(shortCode, request.getHeader("User-Agent"), request.getRemoteAddr());

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleException(RuntimeException ex) {
        if (ex.getMessage().contains("Rate limit")) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ex.getMessage());
        }
        if (ex.getMessage().contains("not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    @Data
    static class ShortenRequest {
        private String originalUrl;
    }

    @Data
    static class ShortenResponse {
        private final String shortUrl;
        
        public ShortenResponse(String shortUrl) {
            this.shortUrl = shortUrl;
        }
    }
}
