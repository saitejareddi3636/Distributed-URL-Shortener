package com.portfolio.urlshortener.exception;

public class LinkInactiveException extends RuntimeException {

    public LinkInactiveException(String message) {
        super(message);
    }
}
