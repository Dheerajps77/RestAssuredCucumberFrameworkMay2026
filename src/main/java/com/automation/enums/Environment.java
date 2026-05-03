package com.automation.enums;

public enum Environment {

    QA("https://qa-api.example.com"),
    UAT("https://uat-api.example.com"),
    PROD("https://api.example.com");

    private final String baseUri;

    Environment(String baseUri) {
        this.baseUri = baseUri;
    }

    public String getBaseUri() {
        return baseUri;
    }
}
