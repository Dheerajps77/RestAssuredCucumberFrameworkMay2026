package com.automation.enums;

public enum Endpoints {
    // User Endpoints
    CREATE_USER("/api/users", "POST"),
    GET_USER("/api/users/{id}", "GET"),
    GET_ALL_USERS("/api/users", "GET"),
    UPDATE_USER("/api/users/{id}", "PUT"),
    DELETE_USER("/api/users/{id}", "DELETE"),

    // Auth Endpoints
    LOGIN("/api/auth/login", "POST"),
    LOGOUT("/api/auth/logout", "POST"),
    REFRESH_TOKEN("/api/auth/refresh", "POST"),

    // Order Endpoints
    CREATE_ORDER("/api/orders", "POST"),
    GET_ORDER("/api/orders/{id}", "GET"),
    GET_ALL_ORDERS("/api/orders", "GET"),
    UPDATE_ORDER("/api/orders/{id}", "PUT"),
    DELETE_ORDER("/api/orders/{id}", "DELETE");

    private final String path;
    private final String method;

    Endpoints(String path, String method) {
        this.path = path;
        this.method = method;
    }

    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }
}
