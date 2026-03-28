package com.portfolio.urlshortener.service;

import com.portfolio.urlshortener.dto.CreateShortUrlRequest;
import com.portfolio.urlshortener.dto.UrlResponse;

public interface UrlMappingService {

    UrlResponse createShortUrl(CreateShortUrlRequest request);

    String resolveOriginalUrl(String shortCode);

    UrlResponse getDetails(String shortCode);

    void deactivate(String shortCode);
}
