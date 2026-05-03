package com.automation.tests;

import com.automation.api.UserAPI;
import com.automation.config.ConfigReader;
import com.automation.enums.Environment;
import com.automation.pojo.User;
import com.automation.utils.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Properties;

/**
 * Demo Test: Shows how to use SerializationUtility, DeserializationUtility,
 * ExternalDataProvider, ComplexJsonValidator, and DataValidationBuilder
 * together for comprehensive API testing.
 *
 * This example demonstrates:
 * 1. Loading test data from CSV, JSON, and Properties files
 * 2. Creating user from external data
 * 3. Validating response with multiple approaches
 * 4. Deserializing response to objects
 */
public class DataUtilitiesDemoTest {
    private static final Logger logger = LogManager.getLogger(DataUtilitiesDemoTest.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private UserAPI userAPI;
    private String baseUri;

    @BeforeClass
    public void setUp() {
        logger.info("===== DATA UTILITIES DEMO TEST SETUP =====");
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        baseUri = configReader.getBaseUri();
        userAPI = new UserAPI(baseUri);
        logger.info("Setup completed");
    }

    /**
     * DEMO 1: Load user data from CSV and validate response
     */
    @Test(description = "Demo: Create user from CSV data and validate with DataValidationBuilder")
    public void demo1_CreateUserFromCsv() throws Exception {
        logger.info("\n========== DEMO 1: CSV Data Loading ==========");

        // STEP 1: Load test data from CSV
        logger.info("Step 1: Loading user data from CSV file (users.csv)");
        Map<String, String> csvUserData = ExternalDataProvider.loadFromCsv("users.csv").get(0);
        logger.info("CSV Data loaded: {}", csvUserData);

        // STEP 2: Create User object from CSV data
        logger.info("Step 2: Creating user object from CSV data");
        User user = new User(
                csvUserData.get("firstName"),
                csvUserData.get("lastName"),
                csvUserData.get("email"),
                csvUserData.get("username")
        );
        user.setPassword(csvUserData.get("password"));
        logger.info("User object created: {} {}", user.getFirstName(), user.getLastName());

        // STEP 3: Serialize user to JSON (using SerializationUtility)
        logger.info("Step 3: Serializing user to JSON");
        String userJson = SerializationUtility.toJsonPretty(user);
        logger.info("Serialized JSON:\n{}", userJson);

        // STEP 4: Create user via API
        logger.info("Step 4: Creating user via API");
        Response createResponse = userAPI.createUser(user);

        // STEP 5: Validate response using DataValidationBuilder (Comprehensive validation)
        logger.info("Step 5: Validating response with DataValidationBuilder");
        new DataValidationBuilder(createResponse)
                .validateStatusCode(201)
                .validateJsonPath("$.username", csvUserData.get("username"))
                .validateJsonPath("$.email", csvUserData.get("email"))
                .validateJsonPathNotNull("$.id")
                .printValidationReport();

        logger.info("✓ DEMO 1 PASSED: CSV data successfully loaded and validated\n");
    }

    /**
     * DEMO 2: Load user data from JSON and validate response
     */
    @Test(description = "Demo: Create user from JSON data and validate with ComplexJsonValidator")
    public void demo2_CreateUserFromJson() throws Exception {
        logger.info("\n========== DEMO 2: JSON Data Loading ==========");

        // STEP 1: Load test data from JSON
        logger.info("Step 1: Loading user data from JSON file (users.json)");
        Map<String, Object> jsonUserData = ExternalDataProvider.loadFromJson("users.json").get(0);
        logger.info("JSON Data loaded: {}", jsonUserData);

        // STEP 2: Deserialize JSON data to User object
        logger.info("Step 2: Deserializing JSON data to User object");
        String userJson = SerializationUtility.toJson(jsonUserData);
        User user = DeserializationUtility.fromJson(userJson, User.class);
        logger.info("User object deserialized: {} {}", user.getFirstName(), user.getLastName());

        // STEP 3: Create user via API
        logger.info("Step 3: Creating user via API");
        Response createResponse = userAPI.createUser(user);
        String responseJson = createResponse.getBody().asString();

        // STEP 4: Validate response using ComplexJsonValidator (Manual path validation)
        logger.info("Step 4: Validating response with ComplexJsonValidator");
        new ComplexJsonValidator(responseJson)
                .valueEquals("$.username", jsonUserData.get("username"))
                .valueEquals("$.email", jsonUserData.get("email"))
                .valueNotNull("$.id")
                .valueNotNull("$.createdAt")
                .assertValid();

        logger.info("✓ DEMO 2 PASSED: JSON data successfully loaded and validated\n");
    }

    /**
     * DEMO 3: Load configuration from Properties and validate against external data
     */
    @Test(description = "Demo: Load properties and validate response against external data")
    public void demo3_ValidateAgainstProperties() throws Exception {
        logger.info("\n========== DEMO 3: Properties Data Loading ==========");

        // STEP 1: Load test data from Properties
        logger.info("Step 1: Loading test configuration from properties file");
        Properties testProps = ExternalDataProvider.loadFromProperties("test-data.properties");
        logger.info("Properties loaded: {} keys", testProps.size());

        // STEP 2: Extract values from properties
        logger.info("Step 2: Extracting values from properties");
        String firstName = testProps.getProperty("user.firstName");
        String lastName = testProps.getProperty("user.lastName");
        String email = testProps.getProperty("user.email");
        String username = testProps.getProperty("user.username");
        logger.info("Properties extracted: firstName={}, lastName={}, email={}", 
                firstName, lastName, email);

        // STEP 3: Create user
        logger.info("Step 3: Creating user");
        User user = new User(firstName, lastName, email, username);
        user.setPassword("DefaultPass@123");

        // STEP 4: Create user via API
        logger.info("Step 4: Creating user via API");
        Response createResponse = userAPI.createUser(user);

        // STEP 5: Validate response against external data
        logger.info("Step 5: Validating response against external data (properties)");
        new DataValidationBuilder(createResponse)
                .validateStatusCode(201)
                .validateAgainstExternalData("$.firstName", "test-data.properties", "user.firstName")
                .validateAgainstExternalData("$.lastName", "test-data.properties", "user.lastName")
                .validateAgainstExternalData("$.email", "test-data.properties", "user.email")
                .assertIsValid();

        logger.info("✓ DEMO 3 PASSED: Properties data successfully validated\n");
    }

    /**
     * DEMO 4: Complete end-to-end validation with all utilities combined
     */
    @Test(description = "Demo: Complete validation combining CSV, JSON, and schema validation")
    public void demo4_CompleteEndToEndValidation() throws Exception {
        logger.info("\n========== DEMO 4: Complete E2E Validation ==========");

        // STEP 1: Load multiple data sources
        logger.info("Step 1: Loading data from multiple sources");
        Map<String, String> csvData = ExternalDataProvider.loadFromCsv("users.csv").get(0);
        Map<String, Object> jsonData = ExternalDataProvider.loadFromJson("users.json").get(0);
        logger.info("CSV and JSON data loaded");

        // STEP 2: Create user from combined data
        logger.info("Step 2: Creating user from combined data sources");
        User user = new User(
                (String) jsonData.get("firstName"),
                (String) jsonData.get("lastName"),
                csvData.get("email"),
                csvData.get("username")
        );
        user.setPassword(csvData.get("password"));
        user.setActive(true);

        // STEP 3: Serialize for logging
        logger.info("Step 3: Serializing user request");
        String requestJson = SerializationUtility.toJsonPretty(user);
        logger.info("Request JSON:\n{}", requestJson);

        // STEP 4: Create user via API
        logger.info("Step 4: Creating user via API");
        Response response = userAPI.createUser(user);

        // STEP 5: Comprehensive validation using DataValidationBuilder
        logger.info("Step 5: Performing comprehensive validation");
        DataValidationBuilder validationBuilder = new DataValidationBuilder(response);
        
        // Validate HTTP status
        validationBuilder.validateStatusCode(201);
        
        // Validate JSON paths
        validationBuilder
                .validateJsonPath("$.username", csvData.get("username"))
                .validateJsonPath("$.firstName", (String) jsonData.get("firstName"))
                .validateJsonPath("$.active", true)
                .validateJsonPathNotNull("$.id")
                .validateJsonPathNotNull("$.createdAt");
        
        // Validate schema (if schema file exists)
        if (JsonSchemaMatcherUtility.schemaFileExists("user-schema.json")) {
            logger.info("Schema found: Validating against schema");
            validationBuilder.validateAgainstSchema("user-schema.json");
        }

        // Print validation report
        logger.info("Step 6: Printing validation report");
        validationBuilder.printValidationReport();

        // Assert all validations passed
        validationBuilder.assertIsValid();

        // STEP 7: Deserialize response to object
        logger.info("Step 7: Deserializing response to User object");
        User responseUser = validationBuilder.deserializeTo(User.class);
        logger.info("Response User: {} {} (ID: {})", 
                responseUser.getFirstName(), 
                responseUser.getLastName(), 
                responseUser.getId());

        logger.info("✓ DEMO 4 PASSED: Complete E2E validation successful\n");
    }

    /**
     * DEMO 5: Fetch user and validate with ComplexJsonValidator
     */
    @Test(description = "Demo: Fetch user data and validate with complex JSON validation")
    public void demo5_FetchAndValidate() throws Exception {
        logger.info("\n========== DEMO 5: Fetch and Complex Validation ==========");

        // STEP 1: Get a user by ID
        logger.info("Step 1: Fetching user by ID");
        Integer userId = 1;
        Response fetchResponse = userAPI.getUserById(userId);
        String responseJson = fetchResponse.getBody().asString();
        logger.info("User fetched. Response:\n{}", SerializationUtility.toJsonPretty(responseJson));

        // STEP 2: Complex JSON validation with chained matchers
        logger.info("Step 2: Validating response with chained matchers");
        new ComplexJsonValidator(responseJson)
                .pathExists("$.id")
                .pathExists("$.username")
                .pathExists("$.email")
                .valueNotNull("$.id")
                .valueNotNull("$.username")
                .valueNotNull("$.email")
                .valueIsType("$.id", Integer.class)
                .valueIsType("$.username", String.class)
                .valueIsType("$.active", Boolean.class)
                .assertValid();

        logger.info("✓ DEMO 5 PASSED: Fetch and validation successful\n");
    }

    /**
     * DEMO 6: Batch validation - Validate multiple records from CSV
     */
    @Test(description = "Demo: Batch validation - create multiple users from CSV and validate all")
    public void demo6_BatchValidation() throws Exception {
        logger.info("\n========== DEMO 6: Batch Validation ==========");

        // STEP 1: Load all users from CSV
        logger.info("Step 1: Loading all users from CSV");
        var allUsers = ExternalDataProvider.loadFromCsv("users.csv");
        logger.info("Loaded {} users from CSV", allUsers.size());

        // STEP 2: Process each user
        logger.info("Step 2: Processing and validating each user");
        for (int i = 0; i < Math.min(allUsers.size(), 2); i++) {
            Map<String, String> userData = allUsers.get(i);
            logger.info("  Processing user {}: {}", i + 1, userData.get("username"));

            // Create user
            User user = new User(
                    userData.get("firstName"),
                    userData.get("lastName"),
                    userData.get("email"),
                    userData.get("username")
            );
            user.setPassword(userData.get("password"));

            // Create via API
            Response response = userAPI.createUser(user);

            // Validate
            new DataValidationBuilder(response)
                    .validateStatusCode(201)
                    .validateJsonPath("$.username", userData.get("username"))
                    .assertIsValid();

            logger.info("    ✓ User {} validated successfully", userData.get("username"));
        }

        logger.info("✓ DEMO 6 PASSED: Batch validation successful\n");
    }
}

