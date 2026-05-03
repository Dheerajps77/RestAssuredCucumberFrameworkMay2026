package com.automation.stepdefinitions;

import com.automation.api.OrderAPI;
import com.automation.config.ConfigReader;
import com.automation.enums.Environment;
import com.automation.pojo.Order;
import com.automation.utils.RandomDataGenerator;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

public class OrderStepDefinitions {

    private static final Logger logger = LogManager.getLogger(OrderStepDefinitions.class);

    private OrderAPI orderAPI;
    private Response response;
    private Order order;
    private Integer createdOrderId;
    private String baseUri;

    public OrderStepDefinitions() {
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        this.baseUri = configReader.getBaseUri();
        this.orderAPI = new OrderAPI(baseUri);
        logger.info("OrderStepDefinitions initialized");
    }

    @Given("I have order details with userId {int} and status {string}")
    public void givenOrderDetails(Integer userId, String status) {
        order = new Order(
                userId,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                status,
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );
        order.setShippingAddress("123 Main St, City, State 12345");
        logger.info("Order created: {}", order);
    }

    @Given("I have created an order")
    public void givenCreatedOrder() {
        order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                1500.0
        );
        response = orderAPI.createOrder(order);
        createdOrderId = response.as(Order.class).getId();
        logger.info("Order created with ID: {}", createdOrderId);
    }

    @Given("I have an existing order")
    public void givenExistingOrder() {
        givenCreatedOrder();
    }

    @When("I create the order")
    public void whenCreateOrder() {
        logger.info("Creating order...");
        response = orderAPI.createOrder(order);
        Assert.assertNotNull(response, "Response should not be null");
        createdOrderId = response.as(Order.class).getId();
        logger.info("Order created with ID: {}", createdOrderId);
    }

    @When("I fetch the order")
    public void whenFetchOrder() {
        logger.info("Fetching order with ID: {}", createdOrderId);
        response = orderAPI.getOrderById(createdOrderId);
        Assert.assertNotNull(response, "Response should not be null");
    }

    @When("I update the order status to {string}")
    public void whenUpdateOrderStatus(String newStatus) {
        logger.info("Updating order status to: {}", newStatus);
        response = orderAPI.updateOrderStatus(createdOrderId, newStatus);
        Assert.assertNotNull(response, "Response should not be null");
    }

    @When("I delete the order")
    public void whenDeleteOrder() throws Exception {
        logger.info("Deleting order with ID: {}", createdOrderId);
        response = orderAPI.deleteOrder(createdOrderId);
        Assert.assertNotNull(response, "Response should not be null");
    }

    @When("I fetch all orders")
    public void whenFetchAllOrders() {
        logger.info("Fetching all orders...");
        response = orderAPI.getAllOrders();
        Assert.assertNotNull(response, "Response should not be null");
    }

    @Then("the response status code should be {int}")
    public void thenResponseStatusCode(int expectedStatus) {
        int actualStatus = response.getStatusCode();
        logger.info("Expected status: {}, Actual status: {}", expectedStatus, actualStatus);
        Assert.assertEquals(actualStatus, expectedStatus,
                String.format("Status code mismatch. Expected: %d, Actual: %d", expectedStatus, actualStatus));
    }

    @Then("the response should contain the order data")
    public void thenResponseContainsOrderData() {
        logger.info("Validating order response data");
        Order responseOrder = response.as(Order.class);

        Assert.assertNotNull(responseOrder.getId(), "Order ID should not be null");
        Assert.assertEquals(responseOrder.getUserId(), order.getUserId(), "User ID should match");

        logger.info("Order response validation passed");
    }

    @Then("the order status should be {string}")
    public void thenOrderStatusShouldBe(String expectedStatus) {
        Order responseOrder = response.as(Order.class);
        String actualStatus = responseOrder.getStatus();
        logger.info("Expected status: {}, Actual status: {}", expectedStatus, actualStatus);
        Assert.assertEquals(actualStatus, expectedStatus, "Order status should match");
    }

    @And("the response should have content type JSON")
    public void andResponseHasJsonContentType() {
        String contentType = response.getContentType();
        logger.info("Response content type: {}", contentType);
        Assert.assertTrue(contentType.contains("application/json"),
                "Content type should be JSON");
    }
}
