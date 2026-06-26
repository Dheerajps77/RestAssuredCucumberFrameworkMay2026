package com.automation.FilterAndSpecifications;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.ContentType;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

public class FilterAndSpecificationsEnterpriseLevelUtility {

    /*
     =====================================================
                    FILTER UTILITIES
     =====================================================
     */

    public static class RetryFilter implements Filter {
        private final int maxRetry;

        public RetryFilter(int maxRetry) {
            this.maxRetry = maxRetry;
        }

        @Override
        public Response filter(FilterableRequestSpecification req, FilterableResponseSpecification res, FilterContext ctx) {
            Response response = null;
            for (int i = 1; i <= maxRetry; i++) {
                response = ctx.next(req, res);
                if (response.statusCode() < 500) {
                    return response;
                }
                System.out.println("Retry Attempt : " + i);
            }

            return response;
        }
    }

    public static class CorrelationFilter implements Filter {

        @Override
        public Response filter(FilterableRequestSpecification req, FilterableResponseSpecification res, FilterContext ctx) {
            String correlationId = UUID.randomUUID().toString();
            req.header("X-Correlation-ID", correlationId);
            return ctx.next(req, res);
        }
    }

    public static class AuthenticationFilter implements Filter {
        @Override
        public Response filter(FilterableRequestSpecification req, FilterableResponseSpecification res, FilterContext ctx) {
            req.header("Authorization", "Bearer enterpriseToken");
            return ctx.next(req, res);
        }
    }

    public static class PerformanceFilter implements Filter {
        @Override
        public Response filter(FilterableRequestSpecification req,
                               FilterableResponseSpecification res,
                               FilterContext ctx) {

            long start = System.currentTimeMillis();
            Response response = ctx.next(req, res);

            long end = System.currentTimeMillis();
            long total = end - start;
            System.out.println("Response Time : " + total);
            if (total > 3000) {
                throw new RuntimeException("API is slow");
            }
            return response;
        }
    }

    public static class HeaderValidationFilter implements Filter {
        private static final List<String>
                BLACKLISTED_HEADERS = Arrays.asList("Server", "X-Powered-By");

        @Override
        public Response filter(FilterableRequestSpecification req, FilterableResponseSpecification res,
                               FilterContext ctx) {
            Response response = ctx.next(req, res);
            Headers headers = response.getHeaders();

            for (String header : BLACKLISTED_HEADERS) {
                if (headers.hasHeaderWithName(header)) {
                    throw new RuntimeException("Blacklisted Header Found");
                }
            }
            return response;
        }
    }

    public static class CustomLoggingFilter implements Filter {

        @Override
        public Response filter(FilterableRequestSpecification req, FilterableResponseSpecification res,
                               FilterContext ctx) {
            System.out.println("URI : " + req.getURI());
            System.out.println("METHOD : " + req.getMethod());
            Response response = ctx.next(req, res);
            System.out.println("STATUS : " + response.statusCode());
            return response;
        }
    }

    /*
     =====================================================
                REQUEST SPECIFICATIONS
     =====================================================
     */

    public static class RequestSpecifications {
        public static RequestSpecification getBaseRequestSpec() {
            return new RequestSpecBuilder()
                    .setBaseUri("https://reqres.in")
                    .setContentType(ContentType.JSON)
                    .addHeader("Accept", "application/json")
                    .setRelaxedHTTPSValidation()
                    .addFilter(new RetryFilter(3))
                    .addFilter(new CorrelationFilter())
                    .addFilter(new AuthenticationFilter())
                    .addFilter(new PerformanceFilter())
                    .addFilter(new HeaderValidationFilter())
                    .addFilter(new CustomLoggingFilter())
                    .build();
        }
    }

    /*
     =====================================================
                RESPONSE SPECIFICATIONS
     =====================================================
     */

    public static class ResponseSpecifications {
        public static ResponseSpecification getBaseResponseSpec() {
            return new ResponseSpecBuilder()
                    .expectStatusCode(200)
                    .expectContentType(ContentType.JSON)
                    .expectResponseTime(lessThan(5000L))
                    .build();
        }
    }

    /*
     =====================================================
                        TEST USAGE
     =====================================================
     */

    @Test
    public void validateEnterpriseFramework() {
        given()
                .spec(RequestSpecifications.getBaseRequestSpec())
                .when()
                .get("/api/users?page=2")
                .then()
                .spec(ResponseSpecifications.getBaseResponseSpec());
    }
}
