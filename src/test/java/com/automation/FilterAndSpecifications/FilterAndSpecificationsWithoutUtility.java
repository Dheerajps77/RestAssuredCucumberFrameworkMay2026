package com.automation.FilterAndSpecifications;

import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.filter.time.TimingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

public class FilterAndSpecificationsWithoutUtility {
    /*
     =====================================================
                        FILTERS
     =====================================================
     */

    @Test
    public void validateRequestLoggingFilter() {
        given()
                .filter(new RequestLoggingFilter())
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateResponseLoggingFilter() {

        given()
                .filter(new ResponseLoggingFilter())
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateErrorLoggingFilter() {

        given()

                .filter(new ErrorLoggingFilter())
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateTimingFilter() {

        given()
                .filter(new TimingFilter())
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateCustomInlineFilter() {

        given()
                .filter((req, res, ctx) -> {
                    System.out.println(
                            "Before Request");
                    Response response =ctx.next(req, res);
                    System.out.println("After Response");
                    return response;
                })

                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateMultipleFilters() {

        given()
                .filter(new RequestLoggingFilter())
                .filter(new ResponseLoggingFilter())
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    /*
     =====================================================
                REQUEST SPECIFICATIONS
     =====================================================
     */

    @Test
    public void validateBaseURI() {

        given()
                .baseUri("https://reqres.in")
                .when()
                .get("/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateHeader() {
        given()
                .header("Authorization","Bearer xyz")
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateContentType() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"john\"}")
                .when()
                .post("https://reqres.in/api/users")
                .then()
                .statusCode(201);
    }

    @Test
    public void validateQueryParam() {
        given()
                .queryParam("page", 2)
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateCookie() {
        given()
                .cookie("session-id", "12345")
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateSSL() {

        given()
                .relaxedHTTPSValidation()
                .when()
                .get("https://self-signed.badssl.com")
                .then()
                .statusCode(200);
    }

    /*
     =====================================================
                RESPONSE VALIDATIONS
     =====================================================
     */

    @Test
    public void validateStatusCode() {

        given()
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void validateContentTypeResponse() {

        given()
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .contentType(ContentType.JSON);
    }

    @Test
    public void validateHeaderResponse() {
        given()
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .header("Content-Type","application/json; charset=utf-8");
    }

    @Test
    public void validateResponseTime() {
        given()
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .time(lessThan(3000L));
    }

    @Test
    public void validateBodyResponse() {

        given()
                .when()
                .get("https://reqres.in/api/users?page=2")
                .then()
                .body("page",equalTo(2));
    }

    @Test
    public void validateCookieResponse() {

        given()
                .when()
                .get("https://reqres.in/api/users")
                .then()
                .statusCode(200);
    }
}
