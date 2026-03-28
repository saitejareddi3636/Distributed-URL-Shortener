package com.portfolio.urlshortener.service.impl;

import com.portfolio.urlshortener.dto.CreateShortUrlRequest;
import com.portfolio.urlshortener.dto.UrlResponse;
import com.portfolio.urlshortener.entity.UrlMapping;
import com.portfolio.urlshortener.exception.ConflictException;
import com.portfolio.urlshortener.exception.LinkExpiredException;
import com.portfolio.urlshortener.exception.LinkInactiveException;
import com.portfolio.urlshortener.exception.ResourceNotFoundException;
import com.portfolio.urlshortener.mapper.UrlMappingMapper;
import com.portfolio.urlshortener.repository.UrlMappingRepository;
import com.portfolio.urlshortener.service.UrlMappingService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.OffsetDateTime;

@Service
public class UrlMappingServiceImpl implements UrlMappingService {

    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final UrlMappingRepository urlMappingRepository;
    private final UrlMappingMapper urlMappingMapper;
    private final SecureRandom secureRandom;
    private final int shortCodeLength;
    private final int maxRetry;

    public UrlMappingServiceImpl(
            UrlMappingRepository urlMappingRepository,
            UrlMappingMapper urlMappingMapper,
            @Value("${app.short-code.length}") int shortCodeLength,
            @Value("${app.short-code.max-retry}") int maxRetry
    ) {
        this.urlMappingRepository = urlMappingRepository;
        this.urlMappingMapper = urlMappingMapper;
        this.shortCodeLength = shortCodeLength;
        this.maxRetry = maxRetry;
        this.secureRandom = new SecureRandom();
    }

    @Override
    @Transactional
    public UrlResponse createShortUrl(CreateShortUrlRequest request) {
        String shortCode = buildShortCode(request.getCustomAlias());

        UrlMapping mapping = new UrlMapping();
        mapping.setOriginalUrl(request.getOriginalUrl());
        mapping.setShortCode(shortCode);
        mapping.setExpiresAt(request.getExpiresAt());
        mapping.setActive(true);

        return urlMappingMapper.toResponse(urlMappingRepository.save(mapping));
    }

    @Override
    public String resolveOriginalUrl(String shortCode) {
        UrlMapping mapping = findByShortCode(shortCode);
        validateAccessible(mapping);
        return mapping.getOriginalUrl();
    }

    @Override
    public UrlResponse getDetails(String shortCode) {
        UrlMapping mapping = findByShortCode(shortCode);
        return urlMappingMapper.toResponse(mapping);
    }

    @Override
    @Transactional
    public void deactivate(String shortCode) {
        UrlMapping mapping = findByShortCode(shortCode);
        mapping.setActive(false);
        mapping.setDeactivatedAt(OffsetDateTime.now());
        urlMappingRepository.save(mapping);
    }

    private UrlMapping findByShortCode(String shortCode) {
        return urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short code not found: " + shortCode));
    }

    private void validateAccessible(UrlMapping mapping) {
        if (!Boolean.TRUE.equals(mapping.getActive())) {
            throw new LinkInactiveException("Short code is inactive: " + mapping.getShortCode());
        }

        if (mapping.isExpired()) {
            throw new LinkExpiredException("Short code is expired: " + mapping.getShortCode());
        }
    }

    private String buildShortCode(String customAlias) {
        if (customAlias != null && !customAlias.isBlank()) {
            if (urlMappingRepository.existsByShortCode(customAlias)) {
                throw new ConflictException("Custom alias already exists: " + customAlias);
            }
            return customAlias;
        }

        for (int attempt = 0; attempt < maxRetry; attempt++) {
            String candidate = generateRandomCode();
            if (!urlMappingRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }

        throw new ConflictException("Unable to generate unique short code after retries");
    }

    private String generateRandomCode() {
        StringBuilder builder = new StringBuilder(shortCodeLength);
        for (int i = 0; i < shortCodeLength; i++) {
            builder.append(BASE62.charAt(secureRandom.nextInt(BASE62.length())));
        }
        return builder.toString();
    }
}
