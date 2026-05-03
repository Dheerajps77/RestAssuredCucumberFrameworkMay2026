package com.automation.api;

import com.automation.enums.Endpoints;
import com.automation.exceptions.APIException;
import com.automation.pojo.Order;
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
 * OrderAPI class for all order-related API operations.
 * Implements CRUD operations for orders.
 * Follows the API Object Model pattern.
 *
 * Design Pattern: API Object Model, Retry Pattern
 */
public class OrderAPI {
    private static final Logger logger = LogManager.getLogger(OrderAPI.class);

    private String baseUri;

    public OrderAPI(String baseUri) {
        this.baseUri = baseUri;
        logger.info("OrderAPI initialized with base URI: {}", baseUri);
    }

    /**
     * Creates a new order.
     * POST /api/orders
     *
     * @param order Order object with required fields
     * @return Response object
     */
    public Response createOrder(Order order) {
        logger.info("Creating new order");

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .body(order)
                            .when()
                            .post(Endpoints.CREATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.createdResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error creating order", e);
            throw new APIException("Failed to create order: " + e.getMessage(), e);
        }
    }

    /**
     * Creates order with map-based payload.
     *
     * @param orderPayload Order data as map
     * @return Response object
     */
    public Response createOrderWithMap(Map<String, Object> orderPayload) {
        logger.info("Creating order with map payload");

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .body(orderPayload)
                            .when()
                            .post(Endpoints.CREATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.createdResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error creating order with map payload", e);
            throw new APIException("Failed to create order: " + e.getMessage(), e);
        }
    }

    /**
     * Gets order by ID.
     * GET /api/orders/{id}
     *
     * @param orderId Order ID
     * @return Response object
     */
    public Response getOrderById(Integer orderId) {
        logger.info("Getting order with ID: {}", orderId);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .when()
                            .get(Endpoints.GET_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error getting order by ID: {}", orderId, e);
            throw new APIException("Failed to get order: " + e.getMessage(), e);
        }
    }

    /**
     * Gets all orders.
     * GET /api/orders
     *
     * @return Response object
     */
    public Response getAllOrders() {
        logger.info("Getting all orders");

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .when()
                            .get(Endpoints.GET_ALL_ORDERS.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error getting all orders", e);
            throw new APIException("Failed to get all orders: " + e.getMessage(), e);
        }
    }

    /**
     * Gets orders with filters and pagination.
     *
     * @param queryParams Query parameters as map
     * @return Response object
     */
    public Response getOrdersWithFilters(Map<String, Object> queryParams) {
        logger.info("Getting orders with filters: {}", queryParams);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .queryParams(queryParams)
                            .when()
                            .get(Endpoints.GET_ALL_ORDERS.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error getting orders with filters", e);
            throw new APIException("Failed to get orders: " + e.getMessage(), e);
        }
    }

    /**
     * Gets orders for a specific user.
     *
     * @param userId User ID
     * @return Response object
     */
    public Response getOrdersByUserId(Integer userId) {
        logger.info("Getting orders for user: {}", userId);

        try {
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("userId", userId);
            return getOrdersWithFilters(queryParams);
        } catch (Exception e) {
            logger.error("Error getting orders for user: {}", userId, e);
            throw new APIException("Failed to get orders: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing order.
     * PUT /api/orders/{id}
     *
     * @param orderId Order ID
     * @param order Updated order object
     * @return Response object
     */
    public Response updateOrder(Integer orderId, Order order) {
        logger.info("Updating order with ID: {}", orderId);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .body(order)
                            .when()
                            .put(Endpoints.UPDATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error updating order with ID: {}", orderId, e);
            throw new APIException("Failed to update order: " + e.getMessage(), e);
        }
    }

    /**
     * Updates order status.
     *
     * @param orderId Order ID
     * @param status New order status
     * @return Response object
     */
    public Response updateOrderStatus(Integer orderId, String status) {
        logger.info("Updating order {} status to: {}", orderId, status);

        try {
            Map<String, Object> statusUpdate = new HashMap<>();
            statusUpdate.put("status", status);

            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .body(statusUpdate)
                            .when()
                            .patch(Endpoints.UPDATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error updating order status for ID: {}", orderId, e);
            throw new APIException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an order.
     * DELETE /api/orders/{id}
     *
     * @param orderId Order ID
     * @return Response object
     */
    public Response deleteOrder(Integer orderId) {
        logger.info("Deleting order with ID: {}", orderId);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .when()
                            .delete(Endpoints.DELETE_ORDER.getPath())
                            .then()
                            .statusCode(204)
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error deleting order with ID: {}", orderId, e);
            throw new APIException("Failed to delete order: " + e.getMessage(), e);
        }
    }

    /**
     * API chaining example: Create order and get ID.
     *
     * @param order Order object
     * @return Created order ID
     */
    public Integer createOrderAndGetId(Order order) {
        logger.info("Creating order and extracting ID");
        Response response = createOrder(order);
        return response.as(Order.class).getId();
    }

    /**
     * API chaining example: Create order and fetch.
     *
     * @param order Order object
     * @return Created Order object with all details
     */
    public Order createOrderAndFetch(Order order) {
        logger.info("Creating order and fetching details");
        Response createResponse = createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response getResponse = getOrderById(orderId);
        return getResponse.as(Order.class);
    }

    /**
     * Gets default request specification with common headers.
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
     * Validates response contains expected order data.
     *
     * @param response Response object
     * @param expectedOrder Expected order data
     * @return true if all fields match, false otherwise
     * @throws APIException if response parsing fails
     */
    public boolean validateOrderResponse(Response response, Order expectedOrder) {
        logger.info("Validating order response");

        try {
            // Parse response to Order object
            Order actualOrder = response.as(Order.class);
            logger.debug("Response parsed to Order object - ID: {}", actualOrder.getId());

            boolean match = true;

            // Validate User ID
            if (expectedOrder.getUserId() != null &&
                    !expectedOrder.getUserId().equals(actualOrder.getUserId())) {
                logger.warn("User ID mismatch - Expected: {}, Actual: {}",
                        expectedOrder.getUserId(), actualOrder.getUserId());
                match = false;
            }

            // Validate Order Number
            if (expectedOrder.getOrderNumber() != null &&
                    !expectedOrder.getOrderNumber().equals(actualOrder.getOrderNumber())) {
                logger.warn("Order number mismatch - Expected: {}, Actual: {}",
                        expectedOrder.getOrderNumber(), actualOrder.getOrderNumber());
                match = false;
            }

            // Validate Status
            if (expectedOrder.getStatus() != null &&
                    !expectedOrder.getStatus().equals(actualOrder.getStatus())) {
                logger.warn("Status mismatch - Expected: {}, Actual: {}",
                        expectedOrder.getStatus(), actualOrder.getStatus());
                match = false;
            }

            if (match) {
                logger.info("✓ Order response validation PASSED");
            } else {
                logger.warn("✗ Order response validation FAILED - Fields do not match");
            }
            return match;

        } catch (IllegalArgumentException e) {
            logger.error("Response parsing error - Invalid JSON format or POJO mapping failed", e);
            throw new APIException("Failed to parse order response - Invalid format: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error during order response validation", e);
            throw new APIException("Error validating order response: " + e.getMessage(), e);
        }
    }
}
