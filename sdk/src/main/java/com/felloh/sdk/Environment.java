package com.felloh.sdk;

/**
 * Felloh payment environment URLs.
 */
public enum Environment {
    PRODUCTION("https://pay.felloh.com/embed/"),
    STAGING("https://pay.staging.felloh.com/embed/"),
    SANDBOX("https://pay.sandbox.felloh.com/embed/");

    private final String baseUrl;

    Environment(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}
