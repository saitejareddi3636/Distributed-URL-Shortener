package com.portfolio.urlshortener.mapper;

import com.portfolio.urlshortener.dto.UrlResponse;
import com.portfolio.urlshortener.entity.UrlMapping;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UrlMappingMapper {

    private final String baseUrl;

    public UrlMappingMapper(@Value("${app.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public UrlResponse toResponse(UrlMapping mapping) {
        UrlResponse response = new UrlResponse();
        response.setShortCode(mapping.getShortCode());
        response.setShortUrl(baseUrl + "/" + mapping.getShortCode());
        response.setOriginalUrl(mapping.getOriginalUrl());
        response.setActive(mapping.getActive());
        response.setCreatedAt(mapping.getCreatedAt());
        response.setExpiresAt(mapping.getExpiresAt());
        return response;
    }
}
