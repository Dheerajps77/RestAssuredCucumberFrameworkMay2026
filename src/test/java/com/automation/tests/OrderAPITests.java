package com.automation.tests;

import com.automation.api.OrderAPI;
import com.automation.config.ConfigReader;
import com.automation.enums.Environment;
import com.automation.pojo.Order;
import com.automation.utils.RandomDataGenerator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class OrderAPITests {

    private static final Logger logger = LogManager.getLogger(OrderAPITests.class);

    private OrderAPI orderAPI;
    private String baseUri;

    @BeforeClass
    public void setUp() {
        logger.info("Setting up OrderAPITests");
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        baseUri = configReader.getBaseUri();
        orderAPI = new OrderAPI(baseUri);
    }

    /**
     * Positive test: Create order with valid data.
     */
    @Test(description = "Create a new order with valid data")
    public void testCreateOrderSuccess() throws Exception {
        logger.info("Test: Creating order with valid data");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );
        order.setShippingAddress("123 Main St, City, State 12345");

        Response response = orderAPI.createOrder(order);

        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201");
        Order responseOrder = response.as(Order.class);
        Assert.assertNotNull(responseOrder.getId(), "Order ID should not be null");

        logger.info("Test passed: Order created successfully with ID: {}", responseOrder.getId());
    }

    /**
     * Positive test: Get order by ID.
     */
    @Test(description = "Get order by ID")
    public void testGetOrderById() throws Exception {
        logger.info("Test: Getting order by ID");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Response createResponse = orderAPI.createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response getResponse = orderAPI.getOrderById(orderId);

        Assert.assertEquals(getResponse.getStatusCode(), 200, "Status code should be 200");
        Order responseOrder = getResponse.as(Order.class);
        Assert.assertEquals(responseOrder.getId(), orderId, "Order ID should match");

        logger.info("Test passed: Order retrieved successfully");
    }

    /**
     * Positive test: Update order status.
     */
    @Test(description = "Update order status")
    public void testUpdateOrderStatus() throws Exception {
        logger.info("Test: Updating order status");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Response createResponse = orderAPI.createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response updateResponse = orderAPI.updateOrderStatus(orderId, "SHIPPED");

        Assert.assertEquals(updateResponse.getStatusCode(), 200, "Status code should be 200");

        logger.info("Test passed: Order status updated successfully");
    }

    /**
     * Positive test: Delete order.
     */
    @Test(description = "Delete order")
    public void testDeleteOrder() throws Exception {
        logger.info("Test: Deleting order");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Response createResponse = orderAPI.createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response deleteResponse = orderAPI.deleteOrder(orderId);

        Assert.assertEquals(deleteResponse.getStatusCode(), 204, "Status code should be 204");

        logger.info("Test passed: Order deleted successfully");
    }

    /**
     * Positive test: API chaining - Create and fetch order.
     */
    @Test(description = "Create order and fetch - API chaining")
    public void testCreateAndFetchOrder() throws Exception {
        logger.info("Test: Create order and fetch (API chaining)");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Order createdOrder = orderAPI.createOrderAndFetch(order);

        Assert.assertNotNull(createdOrder.getId(), "Order ID should not be null");
        Assert.assertEquals(createdOrder.getUserId(), order.getUserId(), "User ID should match");

        logger.info("Test passed: Order created and fetched successfully");
    }

    /**
     * Positive test: Get all orders.
     */
    @Test(description = "Get all orders")
    public void testGetAllOrders() throws Exception {
        logger.info("Test: Getting all orders");

        Response response = orderAPI.getAllOrders();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.getContentType().contains("application/json"),
                "Content type should be JSON");

        logger.info("Test passed: Retrieved all orders successfully");
    }
}
