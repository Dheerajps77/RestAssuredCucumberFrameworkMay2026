package com.automation.tests;

import com.automation.api.UserAPI;
import com.automation.config.ConfigReader;
import com.automation.enums.Environment;
import com.automation.pojo.User;
import com.automation.utils.RandomDataGenerator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class UserAPITests {

    private static final Logger logger = LogManager.getLogger(UserAPITests.class);

    private UserAPI userAPI;
    private String baseUri;

    @BeforeClass
    public void setUp() {
        logger.info("Setting up UserAPITests");
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        baseUri = configReader.getBaseUri();
        userAPI = new UserAPI(baseUri);
    }

    /**
     * Positive test: Create user with valid data.
     */
    @Test(description = "Create a new user with valid data")
    public void testCreateUserSuccess() throws Exception {
        logger.info("Test: Creating user with valid data");

        // Create user with valid data
        User user = new User(
                "John",
                "Doe",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        user.setPhone(RandomDataGenerator.generateRandomPhoneNumber());
        user.setActive(true);

        // Create user
        Response response = userAPI.createUser(user);

        // Assertions
        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201");
        User responseUser = response.as(User.class);
        Assert.assertNotNull(responseUser.getId(), "User ID should not be null");
        Assert.assertEquals(responseUser.getUsername(), user.getUsername(), "Username should match");
        Assert.assertEquals(responseUser.getEmail(), user.getEmail(), "Email should match");

        logger.info("Test passed: User created successfully with ID: {}", responseUser.getId());
    }

    /**
     * Positive test: Get user by ID.
     */
    @Test(description = "Get user by ID")
    public void testGetUserById() throws Exception {
        logger.info("Test: Getting user by ID");

        // Create user first
        User user = new User(
                "Jane",
                "Smith",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        Response createResponse = userAPI.createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        // Get user
        Response getResponse = userAPI.getUserById(userId);

        // Assertions
        Assert.assertEquals(getResponse.getStatusCode(), 200, "Status code should be 200");
        User responseUser = getResponse.as(User.class);
        Assert.assertEquals(responseUser.getId(), userId, "User ID should match");
        Assert.assertEquals(responseUser.getUsername(), user.getUsername(), "Username should match");

        logger.info("Test passed: User retrieved successfully");
    }

    /**
     * Positive test: Update user.
     */
    @Test(description = "Update user details")
    public void testUpdateUser() throws Exception {
        logger.info("Test: Updating user");

        // Create user first
        User user = new User(
                "Bob",
                "Wilson",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        Response createResponse = userAPI.createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        // Update user
        user.setFirstName("Robert");
        user.setLastName("Wilson");
        Response updateResponse = userAPI.updateUser(userId, user);

        // Assertions
        Assert.assertEquals(updateResponse.getStatusCode(), 200, "Status code should be 200");
        User responseUser = updateResponse.as(User.class);
        Assert.assertEquals(responseUser.getFirstName(), "Robert", "First name should be updated");

        logger.info("Test passed: User updated successfully");
    }

    /**
     * Positive test: Delete user.
     */
    @Test(description = "Delete user")
    public void testDeleteUser() throws Exception {
        logger.info("Test: Deleting user");

        // Create user first
        User user = new User(
                "Alice",
                "Brown",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        Response createResponse = userAPI.createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        // Delete user
        Response deleteResponse = userAPI.deleteUser(userId);

        // Assertions
        Assert.assertEquals(deleteResponse.getStatusCode(), 204, "Status code should be 204");

        logger.info("Test passed: User deleted successfully");
    }

    /**
     * Positive test: API chaining - Create and fetch user.
     */
    @Test(description = "Create user and fetch - API chaining")
    public void testCreateAndFetchUser() throws Exception {
        logger.info("Test: Create user and fetch (API chaining)");

        // Create user
        User user = new User(
                "Charlie",
                "Davis",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");

        // Create and fetch user in one operation
        User createdUser = userAPI.createUserAndFetch(user);

        // Assertions
        Assert.assertNotNull(createdUser.getId(), "User ID should not be null");
        Assert.assertEquals(createdUser.getUsername(), user.getUsername(), "Username should match");

        logger.info("Test passed: User created and fetched successfully");
    }

    /**
     * Negative test: Get non-existent user (404).
     */
    @Test(description = "Get non-existent user - should return 404", expectedExceptions = Exception.class)
    public void testGetNonExistentUser() throws Exception {
        logger.info("Test: Getting non-existent user");

        // Try to get user with invalid ID
        Response response = userAPI.getUserById(99999);

        // Assertions
        Assert.assertEquals(response.getStatusCode(), 404, "Status code should be 404");

        logger.info("Test passed: Correctly returned 404 for non-existent user");
    }

    /**
     * Positive test: Get all users.
     */
    @Test(description = "Get all users")
    public void testGetAllUsers() throws Exception {
        logger.info("Test: Getting all users");

        Response response = userAPI.getAllUsers();

        // Assertions
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.getContentType().contains("application/json"),
                "Content type should be JSON");

        logger.info("Test passed: Retrieved all users successfully");
    }
}
