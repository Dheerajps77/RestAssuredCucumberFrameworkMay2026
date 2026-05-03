package com.automation.api;

import com.automation.enums.Endpoints;
import com.automation.exceptions.APIException;
import com.automation.filters.HeaderMaskingFilter;
import com.automation.pojo.User;
import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.ResponseSpecificationBuilder;
import com.automation.utils.RetryUtil;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * UserAPI class for all user-related API operations.
 * Implements common CRUD operations: Create, Read, Update, Delete.
 * Follows the Page Object Model pattern adapted for APIs.
 *
 * Design Pattern: API Object Model, Retry Pattern
 */
public class UserAPI {
    private static final Logger logger = LogManager.getLogger(UserAPI.class);

    private String baseUri;

    public UserAPI(String baseUri) {
        this.baseUri = baseUri;
        logger.info("UserAPI initialized with base URI: {}", baseUri);
    }

    /**
     * Creates a new user.
     * POST /api/users
     *
     * @param user User object with required fields
     * @return Response object
     */
    public Response createUser(User user) throws Exception {
        logger.info("Creating new user: {}", user.getUsername());

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .body(user)
                        .when()
                        .post(Endpoints.CREATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.createdResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Creates a new user with map-based payload.
     *
     * @param userPayload User data as map
     * @return Response object
     */
    public Response createUserWithMap(Map<String, Object> userPayload) throws Exception {
        logger.info("Creating user with map payload: {}", userPayload.get("username"));

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .body(userPayload)
                        .when()
                        .post(Endpoints.CREATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.createdResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Gets user by ID.
     * GET /api/users/{id}
     *
     * @param userId User ID
     * @return Response object
     */
    public Response getUserById(Integer userId) throws Exception {
        logger.info("Getting user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .when()
                        .get(Endpoints.GET_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Gets all users.
     * GET /api/users
     *
     * @return Response object
     */
    public Response getAllUsers() throws Exception {
        logger.info("Getting all users");

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .when()
                        .get(Endpoints.GET_ALL_USERS.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Gets users with query parameters (pagination, filtering).
     *
     * @param queryParams Query parameters as map
     * @return Response object
     */
    public Response getUsersWithFilters(Map<String, Object> queryParams) throws Exception {
        logger.info("Getting users with filters: {}", queryParams);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .queryParams(queryParams)
                        .when()
                        .get(Endpoints.GET_ALL_USERS.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Updates an existing user.
     * PUT /api/users/{id}
     *
     * @param userId User ID
     * @param user Updated user object
     * @return Response object
     */
    public Response updateUser(Integer userId, User user) throws Exception {
        logger.info("Updating user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .body(user)
                        .when()
                        .put(Endpoints.UPDATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Updates user with partial data (PATCH).
     *
     * @param userId User ID
     * @param updateData Partial update data as map
     * @return Response object
     */
    public Response partialUpdateUser(Integer userId, Map<String, Object> updateData) throws Exception {
        logger.info("Partially updating user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .body(updateData)
                        .when()
                        .patch(Endpoints.UPDATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Deletes a user.
     * DELETE /api/users/{id}
     *
     * @param userId User ID
     * @return Response object
     */
    public Response deleteUser(Integer userId) throws Exception {
        logger.info("Deleting user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .when()
                        .delete(Endpoints.DELETE_USER.getPath())
                        .then()
                        .statusCode(204)
                        .extract()
                        .response();
            }
        });
    }

    /**
     * API chaining example: Create user and return ID.
     *
     * @param user User object
     * @return Created user ID
     */
    public Integer createUserAndGetId(User user) throws Exception {
        logger.info("Creating user and extracting ID for: {}", user.getUsername());
        Response response = createUser(user);
        return response.as(User.class).getId();
    }

    /**
     * API chaining example: Create user then fetch the created user.
     *
     * @param user User object
     * @return Created User object with all details
     */
    public User createUserAndFetch(User user) throws Exception {
        logger.info("Creating user and fetching details for: {}", user.getUsername());
        Response createResponse = createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        Response getResponse = getUserById(userId);
        return getResponse.as(User.class);
    }

    /**
     * Gets default request specification with common headers and filters.
     *
     * @return RequestSpecification
     */
    private RequestSpecification getDefaultRequestSpec() {
        return new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging()
                .build();
    }

    /**
     * Validates response contains expected user data.
     *
     * @param response Response object
     * @param expectedUser Expected user data
     * @return true if all fields match, false otherwise
     */
    public boolean validateUserResponse(Response response, User expectedUser) {
        logger.info("Validating user response");

        try {
            User actualUser = response.as(User.class);

            boolean match = true;
            if (expectedUser.getFirstName() != null &&
                    !expectedUser.getFirstName().equals(actualUser.getFirstName())) {
                logger.warn("First name mismatch");
                match = false;
            }
            if (expectedUser.getLastName() != null &&
                    !expectedUser.getLastName().equals(actualUser.getLastName())) {
                logger.warn("Last name mismatch");
                match = false;
            }
            if (expectedUser.getEmail() != null &&
                    !expectedUser.getEmail().equals(actualUser.getEmail())) {
                logger.warn("Email mismatch");
                match = false;
            }
            if (expectedUser.getUsername() != null &&
                    !expectedUser.getUsername().equals(actualUser.getUsername())) {
                logger.warn("Username mismatch");
                match = false;
            }

            if (match) {
                logger.info("User response validation passed");
            }
            return match;
        } catch (Exception e) {
            logger.error("Error validating user response", e);
            throw new APIException("Error validating user response", e);
        }
    }
}
