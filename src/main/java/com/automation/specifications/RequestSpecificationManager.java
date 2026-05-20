package com.automation.specifications;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.io.File;
import java.util.Map;

public final class RequestSpecificationManager {

    private RequestSpecificationManager() {
    }
   // BASE REQUEST SPECIFICATION
    public static RequestSpecification getBaseRequestSpecification() {

        return new RequestSpecBuilder()
                .setBaseUri("https://reqres.in")
                .setBasePath(" ")
                .setContentType(ContentType.JSON)
                .addHeader("Accept","application/json")
                .addCookie("", "")
                .setAccept(ContentType.JSON)
                .setPort(443)
                .setSessionId(" ")
                .log(LogDetail.ALL)
                .build();
    }

    // AUTHENTICATION SUPPORT
    public static RequestSpecification withBearerToken(String token) {
        return getBaseRequestSpecification()
                .header("Authorization","Bearer " + token);
    }

    /*
     ======================================================
                QUERY PARAM SUPPORT
     ======================================================
     */

    public static RequestSpecification withQueryParams(Map<String, Object> queryParams) {
        return getBaseRequestSpecification()
                .queryParams(queryParams);
    }

    /*
     ======================================================
                PATH PARAM SUPPORT
     ======================================================
     */

    public static RequestSpecification  withPathParams(Map<String, Object> pathParams) {
        return getBaseRequestSpecification()
                .pathParams(pathParams);
    }

    /*
     ======================================================
                HEADER SUPPORT
     ======================================================
     */

    public static RequestSpecification withHeaders(Map<String, String> headers) {
        return getBaseRequestSpecification()
                .headers(headers);
    }

    /*
     ======================================================
                COOKIE SUPPORT
     ======================================================
     */

    public static RequestSpecification withCookies(Map<String, String> cookies) {
        return getBaseRequestSpecification()
                .cookies(cookies);
    }

    /*
     ======================================================
                SSL SUPPORT
     ======================================================
     */

    public static RequestSpecification withRelaxedSSL() {
        return getBaseRequestSpecification()
                .relaxedHTTPSValidation();
    }

    /*
     ======================================================
                TIMEOUT SUPPORT
     ======================================================
     */

    public static RequestSpecification withTimeouts() {

        return getBaseRequestSpecification()
                .config(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                                .setParam("http.connection.timeout",10000)
                                                .setParam("http.socket.timeout",10000)));
    }

    /*
     ======================================================
                MULTIPART SUPPORT
     ======================================================
     */

    public static RequestSpecification withMultipart(File file) {
        return getBaseRequestSpecification()
                .multiPart(file);
    }

    /*
     ======================================================
                PROXY SUPPORT
     ======================================================
     */

    public static RequestSpecification withProxy() {
        return getBaseRequestSpecification()
                .proxy("proxy.company.com",8080);
    }
}