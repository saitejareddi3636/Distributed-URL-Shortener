package com.portfolio.urlshortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public class CreateShortUrlRequest {

    @NotBlank(message = "originalUrl is required")
    @Pattern(regexp = "^(https?://).+", message = "originalUrl must start with http:// or https://")
    @Size(max = 2048)
    private String originalUrl;

    @Pattern(regexp = "^[a-zA-Z0-9_-]{4,32}$", message = "customAlias must be 4-32 chars and use letters, numbers, _ or -")
    private String customAlias;

    @Future(message = "expiresAt must be in the future")
    private OffsetDateTime expiresAt;

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(String customAlias) {
        this.customAlias = customAlias;
    }

    public OffsetDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(OffsetDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
