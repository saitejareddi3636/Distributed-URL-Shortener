package com.portfolio.urlshortener.controller;

import com.portfolio.urlshortener.dto.CreateShortUrlRequest;
import com.portfolio.urlshortener.dto.UrlResponse;
import com.portfolio.urlshortener.service.UrlMappingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@Validated
public class UrlController {

    private final UrlMappingService urlMappingService;

    public UrlController(UrlMappingService urlMappingService) {
        this.urlMappingService = urlMappingService;
    }

    @PostMapping("/api/urls")
    public ResponseEntity<UrlResponse> createShortUrl(@Valid @RequestBody CreateShortUrlRequest request) {
        UrlResponse response = urlMappingService.createShortUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = urlMappingService.resolveOriginalUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(originalUrl)).build();
    }

    @GetMapping("/api/urls/{shortCode}")
    public ResponseEntity<UrlResponse> getDetails(@PathVariable String shortCode) {
        return ResponseEntity.ok(urlMappingService.getDetails(shortCode));
    }

    @DeleteMapping("/api/urls/{shortCode}")
    public ResponseEntity<Void> deactivate(@PathVariable String shortCode) {
        urlMappingService.deactivate(shortCode);
        return ResponseEntity.noContent().build();
    }
}
