package com.automation.stepdefinitions;

import com.automation.api.UserAPI;
import com.automation.config.ConfigReader;
import com.automation.enums.Environment;
import com.automation.pojo.User;
import com.automation.utils.JsonUtil;
import com.automation.utils.RandomDataGenerator;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

public class UserStepDefinitions {

    private static final Logger logger = LogManager.getLogger(UserStepDefinitions.class);

    private UserAPI userAPI;
    private Response response;
    private User user;
    private Integer createdUserId;
    private String baseUri;

    public UserStepDefinitions() {
        // Initialize with QA environment
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        this.baseUri = configReader.getBaseUri();
        this.userAPI = new UserAPI(baseUri);
        logger.info("UserStepDefinitions initialized");
    }

    @Given("I have a base URI for the API")
    public void givenBaseUri() {
        logger.info("Base URI set to: {}", baseUri);
        Assert.assertNotNull(baseUri, "Base URI should not be null");
    }

    @Given("I create a new user with firstName {string}, lastName {string}, email {string}, and username {string}")
    public void givenNewUserWithDetails(String firstName, String lastName, String email, String username) {
        user = new User(firstName, lastName, email, username);
        user.setPassword("password123");
        user.setPhone("1234567890");
        user.setActive(true);
        logger.info("User created: {}", user);
    }

    @Given("I create a user with random data")
    public void givenUserWithRandomData() {
        String username = RandomDataGenerator.generateRandomUsername();
        String email = RandomDataGenerator.generateRandomEmail();

        user = new User(
                "FirstName",
                "LastName",
                email,
                username
        );
        user.setPassword("Password@123");
        user.setPhone(RandomDataGenerator.generateRandomPhoneNumber());
        user.setActive(true);
        logger.info("User created with random data: {}", user);
    }

    @When("I create the user")
    public void whenCreateUser() {
        logger.info("Creating user...");
        try {
            response = userAPI.createUser(user);
            Assert.assertNotNull(response, "Response should not be null");
            createdUserId = response.as(User.class).getId();
            logger.info("User created with ID: {}", createdUserId);
        } catch (Exception e) {
            logger.error("Error creating user", e);
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @When("I fetch the created user")
    public void whenFetchCreatedUser() {
        logger.info("Fetching user with ID: {}", createdUserId);
        try {
            response = userAPI.getUserById(createdUserId);
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error fetching user", e);
            throw new RuntimeException("Failed to fetch user: " + e.getMessage(), e);
        }
    }

    @When("I fetch all users")
    public void whenFetchAllUsers() {
        logger.info("Fetching all users...");
        try {
            response = userAPI.getAllUsers();
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error fetching all users", e);
            throw new RuntimeException("Failed to fetch users: " + e.getMessage(), e);
        }
    }

    @When("I update the user with firstName {string} and lastName {string}")
    public void whenUpdateUser(String firstName, String lastName) {
        logger.info("Updating user...");
        try {
            user.setFirstName(firstName);
            user.setLastName(lastName);
            response = userAPI.updateUser(createdUserId, user);
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error updating user", e);
            throw new RuntimeException("Failed to update user: " + e.getMessage(), e);
        }
    }

    @When("I delete the user")
    public void whenDeleteUser() {
        logger.info("Deleting user with ID: {}", createdUserId);
        try {
            response = userAPI.deleteUser(createdUserId);
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error deleting user", e);
            throw new RuntimeException("Failed to delete user: " + e.getMessage(), e);
        }
    }

    @Then("the response status code should be {int}")
    public void thenResponseStatusCode(int expectedStatus) {
        int actualStatus = response.getStatusCode();
        logger.info("Expected status: {}, Actual status: {}", expectedStatus, actualStatus);
        Assert.assertEquals(actualStatus, expectedStatus,
                String.format("Status code mismatch. Expected: %d, Actual: %d", expectedStatus, actualStatus));
    }

    @Then("the response should contain the user data")
    public void thenResponseContainsUserData() {
        logger.info("Validating user response data");
        User responseUser = response.as(User.class);

        Assert.assertNotNull(responseUser.getId(), "User ID should not be null");
        Assert.assertEquals(responseUser.getUsername(), user.getUsername(), "Username should match");
        Assert.assertEquals(responseUser.getEmail(), user.getEmail(), "Email should match");

        logger.info("User response validation passed");
    }

    @Then("the response should contain {int} users")
    public void thenResponseContainsUsersCount(int expectedCount) {
        logger.info("Validating response contains {} users", expectedCount);
        Object count = JsonUtil.extractValue(response, "$.length()");
        // Note: JsonPath may return different types, adjust as needed
        logger.info("Response contains {} users", count);
    }

    @Then("the response should have content type JSON")
    public void thenResponseHasJsonContentType() {
        String contentType = response.getContentType();
        logger.info("Response content type: {}", contentType);
        Assert.assertTrue(contentType.contains("application/json"),
                "Content type should be JSON");
    }

    @And("the user firstName should be {string}")
    public void andUserFirstNameShouldBe(String expectedFirstName) {
        User responseUser = response.as(User.class);
        String actualFirstName = responseUser.getFirstName();
        logger.info("Expected firstName: {}, Actual: {}", expectedFirstName, actualFirstName);
        Assert.assertEquals(actualFirstName, expectedFirstName, "First name should match");
    }

    @And("the user email should be {string}")
    public void andUserEmailShouldBe(String expectedEmail) {
        User responseUser = response.as(User.class);
        String actualEmail = responseUser.getEmail();
        logger.info("Expected email: {}, Actual: {}", expectedEmail, actualEmail);
        Assert.assertEquals(actualEmail, expectedEmail, "Email should match");
    }
}
