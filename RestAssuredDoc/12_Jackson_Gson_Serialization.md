# Jackson & Gson in REST Assured Framework — Complete Deep Dive

---

## The Core Concept First: What Are Serialization and Deserialization?

Before any code, nail these definitions cold — interviewers ask this constantly.

```
Java Object  ──────Serialization──────▶  JSON String / File / Bytes
Java Object  ◀────Deserialization──────  JSON String / File / Bytes
```

| Term                | Direction   | Simple Definition             | Real Example                                 |
|---------------------|-------------|-------------------------------|----------------------------------------------|
| **Serialization**   | Java → JSON | Convert Java object INTO JSON | `Customer` POJO → `{"name":"John","age":30}` |
| **Deserialization** | JSON → Java | Convert JSON INTO Java object | `{"name":"John"}` → `Customer` POJO          |

---

## What Is Being Called — Serialization or Deserialization?

This is a favourite interview trap. Let's answer it definitively:

```java
// ── JACKSON ──────────────────────────────────────────────────

// SERIALIZATION — Java Object → JSON
mapper.writeValueAsString(customer);        // Object → JSON String
mapper.writeValue(file, customer);          // Object → JSON File
mapper.writeValueAsBytes(customer);         // Object → byte[]

// DESERIALIZATION — JSON → Java Object
mapper.readValue(jsonString, Customer.class); // JSON String → Object
mapper.readValue(file, Customer.class);       // JSON File → Object
mapper.readTree(jsonString);                  // JSON String → JsonNode (tree)

// ── GSON ─────────────────────────────────────────────────────

// SERIALIZATION — Java Object → JSON
gson.toJson(customer);                       // Object → JSON String
gson.toJson(customer, writer);               // Object → FileWriter

// DESERIALIZATION — JSON → Java Object
gson.fromJson(jsonString, Customer.class);   // JSON String → Object
gson.fromJson(reader, Customer.class);       // FileReader → Object
JsonParser.parseString(jsonString);          // JSON String → JsonElement (tree)
```

### Quick Decision Table

| Code You Write             | Library | Direction                                 |
|----------------------------|---------|-------------------------------------------|
| `writeValue()`             | Jackson | **Serialization**                         |
| `writeValueAsString()`     | Jackson | **Serialization**                         |
| `readValue()`              | Jackson | **Deserialization**                       |
| `readTree()`               | Jackson | **Deserialization** (into tree, not POJO) |
| `toJson()`                 | Gson    | **Serialization**                         |
| `fromJson()`               | Gson    | **Deserialization**                       |
| `JsonParser.parseString()` | Gson    | **Deserialization** (into tree, not POJO) |

---

## Auto Serialization and Auto Deserialization in REST Assured

This is the **most important concept** for REST Assured frameworks. Most developers manually serialize/deserialize — REST Assured can do it **automatically** with zero boilerplate.

### What Is Auto Serialization?

Auto Serialization = **pass a Java object to `.body()` and REST Assured converts it to JSON automatically** before sending the HTTP request. You never call `objectMapper.writeValueAsString()` yourself.

### What Is Auto Deserialization?

Auto Deserialization = **call `.as(ClassName.class)` on the response and REST Assured converts JSON to your Java object automatically**. You never call `objectMapper.readValue()` yourself.

### Setting Up Auto Serialization/Deserialization

```java
// Method 1: Jackson — configure once globally (in BaseTest or RestAssuredConfig)
RestAssured.config = RestAssuredConfig.config()
    .objectMapperConfig(
        ObjectMapperConfig.objectMapperConfig()
            .jackson2ObjectMapperFactory((cls, charset) ->
                new ObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                    .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            )
    );

// Method 2: Gson — configure once globally
RestAssured.config = RestAssuredConfig.config()
    .objectMapperConfig(
        ObjectMapperConfig.objectMapperConfig()
            .gsonObjectMapperFactory((cls, charset) ->
                new GsonBuilder()
                    .setPrettyPrinting()
                    .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                    .create()
            )
    );
```

### Auto Serialization Example — Sending a POJO as Request Body

```java
// WITHOUT auto serialization (manual — wrong approach):
Customer customer = new Customer("John", "john@test.com", 30);
String json = objectMapper.writeValueAsString(customer); // YOU serialize manually
given()
    .contentType(ContentType.JSON)
    .body(json)                  // pass String
    .post("/customers");

// WITH auto serialization (REST Assured handles it):
Customer customer = new Customer("John", "john@test.com", 30);
given()
    .contentType(ContentType.JSON)
    .body(customer)              // pass the POJO directly — REST Assured serializes it
    .post("/customers");
// REST Assured sees contentType=JSON and body=Object
// → calls Jackson/Gson automatically to convert customer → JSON string
// → sends {"name":"John","email":"john@test.com","age":30}
```

### Auto Deserialization Example — Reading Response into POJO

```java
// WITHOUT auto deserialization (manual — verbose):
Response response = given().get("/customers/1");
String json = response.asString();
Customer customer = objectMapper.readValue(json, Customer.class); // YOU deserialize manually
System.out.println(customer.getName());

// WITH auto deserialization (REST Assured handles it):
Customer customer = given()
    .get("/customers/1")
    .then()
    .extract()
    .as(Customer.class);   // REST Assured calls Jackson/Gson automatically
System.out.println(customer.getName()); // "John"

// OR using .body() extract directly:
Customer customer = given()
    .get("/customers/1")
    .then()
    .statusCode(200)
    .extract()
    .body()
    .as(Customer.class);  // auto deserialization
```

### Auto Deserialization into a List

```java
// Deserialize array response into List<Customer>
List<Customer> customers = given()
    .get("/customers")
    .then()
    .statusCode(200)
    .extract()
    .body()
    .as(new TypeRef<List<Customer>>() {});  // TypeRef for generic types

System.out.println("Total customers: " + customers.size());
customers.forEach(c -> System.out.println(c.getName()));
```

---

## POJO Setup for Serialization / Deserialization

### With Jackson

```java
// Option 1: Full annotations (most explicit)
@JsonInclude(JsonInclude.Include.NON_NULL)  // skip null fields in JSON output
@JsonIgnoreProperties(ignoreUnknown = true) // don't fail if JSON has extra fields
public class Customer {

    @JsonProperty("customer_id")   // maps JSON "customer_id" → Java field "id"
    private int id;

    @JsonProperty("full_name")     // maps JSON "full_name" → Java field "name"
    private String name;

    private String email;          // no annotation = uses field name as-is

    @JsonIgnore                    // this field is NEVER in JSON output or input
    private String internalCode;

    // Jackson requires no-arg constructor for deserialization
    public Customer() {}

    public Customer(int id, String name, String email) {
        this.id    = id;
        this.name  = name;
        this.email = email;
    }

    // Getters and setters required (or use @JsonAutoDetect)
    public int getId()          { return id; }
    public void setId(int id)   { this.id = id; }
    public String getName()     { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail()    { return email; }
    public void setEmail(String email) { this.email = email; }
}

// Option 2: Lombok + Jackson (enterprise standard — zero boilerplate)
@Data                              // generates getters, setters, toString, equals
@NoArgsConstructor                 // Jackson needs this for deserialization
@AllArgsConstructor                // convenient for test data builders
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Customer {
    @JsonProperty("customer_id") private int id;
    @JsonProperty("full_name")   private String name;
    private String email;
    private String phone;
    private Address address;       // nested object — Jackson handles recursively
}
```

### With Gson

```java
// Option 1: Gson annotations
public class Customer {

    @SerializedName("customer_id")   // maps JSON "customer_id" ↔ Java field "id"
    private int id;

    @SerializedName("full_name")
    private String name;

    private String email;

    @Expose(serialize = false, deserialize = false) // exclude from both directions
    private String internalCode;

    // Gson doesn't require no-arg constructor (uses unsafe allocation)
    // but it's good practice to include one
    public Customer() {}
}

// Option 2: Lombok + Gson
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {
    @SerializedName("customer_id") private int id;
    @SerializedName("full_name")   private String name;
    private String email;
}
```

---

## 1. Jackson Utility — Full Enterprise Implementation

```java
package utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.restassured.response.Response;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class JacksonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

    private static final String JSON_FOLDER =
        System.getProperty("user.dir")
        + File.separator + "src"
        + File.separator + "test"
        + File.separator + "resources"
        + File.separator + "JsonFileGenerated";

    // ── SERIALIZATION: Java Object → JSON ────────────────────────────────

    /**
     * SERIALIZATION: Java Object → JSON String
     * Calling: writeValueAsString() = Serialization
     */
    public static String objectToJsonString(Object object) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter()
                         .writeValueAsString(object);
        } catch (IOException e) {
            throw new RuntimeException("Serialization failed: Object → JSON String", e);
        }
    }

    /**
     * SERIALIZATION: Java Object → JSON File
     * Calling: writeValue() = Serialization
     */
    public static void saveObjectAsJson(Object object, String fileName) {
        try {
            ensureFolderExists();
            File file = new File(JSON_FOLDER + File.separator + fileName);
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(file, object);
        } catch (IOException e) {
            throw new RuntimeException("Serialization failed: Object → File", e);
        }
    }

    /**
     * SERIALIZATION: Java Object → byte[]
     * Calling: writeValueAsBytes() = Serialization
     */
    public static byte[] objectToBytes(Object object) {
        try {
            return MAPPER.writeValueAsBytes(object);
        } catch (IOException e) {
            throw new RuntimeException("Serialization failed: Object → bytes", e);
        }
    }

    // ── DESERIALIZATION: JSON → Java Object ──────────────────────────────

    /**
     * DESERIALIZATION: JSON String → Java Object (POJO)
     * Calling: readValue() = Deserialization
     */
    public static <T> T jsonStringToObject(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: JSON String → " + clazz.getSimpleName(), e);
        }
    }

    /**
     * DESERIALIZATION: JSON File → Java Object (POJO)
     * Calling: readValue(File) = Deserialization
     */
    public static <T> T jsonFileToObject(String fileName, Class<T> clazz) {
        try {
            File file = new File(JSON_FOLDER + File.separator + fileName);
            return MAPPER.readValue(file, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: File → " + clazz.getSimpleName(), e);
        }
    }

    /**
     * DESERIALIZATION: JSON String → List<T>
     * Calling: readValue(TypeReference) = Deserialization
     */
    public static <T> List<T> jsonStringToList(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json,
                MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: JSON → List<" + clazz.getSimpleName() + ">", e);
        }
    }

    /**
     * DESERIALIZATION: JSON String → Map<String, Object>
     */
    public static Map<String, Object> jsonStringToMap(String json) {
        try {
            return MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: JSON → Map", e);
        }
    }

    /**
     * DESERIALIZATION: API Response → Java Object (POJO)
     * Calling: readValue() on response body = Deserialization
     */
    public static <T> T responseToObject(Response response, Class<T> clazz) {
        try {
            return MAPPER.readValue(response.asString(), clazz);
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: Response → " + clazz.getSimpleName(), e);
        }
    }

    /**
     * DESERIALIZATION: API Response → List<T>
     */
    public static <T> List<T> responseToList(Response response, Class<T> clazz) {
        try {
            return MAPPER.readValue(response.asString(),
                MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: Response → List<" + clazz.getSimpleName() + ">", e);
        }
    }

    // ── MIXED: Save API Response → File ──────────────────────────────────

    /**
     * DESERIALIZATION + SERIALIZATION:
     * Step 1: Response JSON String → JsonNode  (Deserialization into tree)
     * Step 2: JsonNode → pretty JSON File      (Serialization)
     * This is why readTree() + writeValue() are BOTH needed
     */
    public static void saveResponseAsJson(Response response, String fileName) {
        try {
            ensureFolderExists();
            // Step 1: Deserialize raw string → JsonNode (tree model)
            JsonNode jsonNode = MAPPER.readTree(response.asString());
            // Step 2: Serialize JsonNode → pretty file
            File file = new File(JSON_FOLDER + File.separator + fileName);
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(file, jsonNode);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save response as JSON file", e);
        }
    }

    // ── JsonNode (Tree Model) Operations ─────────────────────────────────

    /**
     * DESERIALIZATION: JSON String → JsonNode (navigate without POJO)
     * Calling: readTree() = Deserialization into tree model
     */
    public static JsonNode toJsonNode(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON to JsonNode", e);
        }
    }

    /**
     * DESERIALIZATION: Response → JsonNode
     */
    public static JsonNode responseToJsonNode(Response response) {
        try {
            return MAPPER.readTree(response.asString());
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse Response to JsonNode", e);
        }
    }

    /**
     * SERIALIZATION: POJO → JsonNode (useful for modifying before sending)
     * Calling: valueToTree() = Serialization into tree model
     */
    public static JsonNode objectToJsonNode(Object object) {
        return MAPPER.valueToTree(object);
    }

    /**
     * DESERIALIZATION: JsonNode → POJO
     * Calling: treeToValue() = Deserialization from tree model
     */
    public static <T> T jsonNodeToObject(JsonNode node, Class<T> clazz) {
        try {
            return MAPPER.treeToValue(node, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert JsonNode to " + clazz.getSimpleName(), e);
        }
    }

    // ── Utility ──────────────────────────────────────────────────────────

    private static void ensureFolderExists() {
        try {
            Files.createDirectories(Paths.get(JSON_FOLDER));
        } catch (IOException e) {
            throw new RuntimeException("Cannot create JSON output folder: " + JSON_FOLDER, e);
        }
    }
}
```

---

## 2. Gson Utility — Full Enterprise Implementation

```java
package utils;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import io.restassured.response.Response;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class GsonUtils {

    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .serializeNulls()               // include null fields in output
        .setFieldNamingPolicy(FieldNamingPolicy.IDENTITY) // use exact field names
        .create();

    private static final String JSON_FOLDER =
        System.getProperty("user.dir")
        + File.separator + "src"
        + File.separator + "test"
        + File.separator + "resources"
        + File.separator + "JsonFileGenerated";

    // ── SERIALIZATION: Java Object → JSON ────────────────────────────────

    /**
     * SERIALIZATION: Java Object → JSON String
     * Calling: toJson() = Serialization
     */
    public static String objectToJsonString(Object object) {
        return GSON.toJson(object);
    }

    /**
     * SERIALIZATION: Java Object → JSON File
     * Calling: toJson(object, writer) = Serialization
     */
    public static void saveObjectAsJson(Object object, String fileName) {
        ensureFolderExists();
        File file = new File(JSON_FOLDER + File.separator + fileName);
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(object, writer);
        } catch (IOException e) {
            throw new RuntimeException("Serialization failed: Object → File", e);
        }
    }

    // ── DESERIALIZATION: JSON → Java Object ──────────────────────────────

    /**
     * DESERIALIZATION: JSON String → Java Object (POJO)
     * Calling: fromJson(String, Class) = Deserialization
     */
    public static <T> T jsonStringToObject(String json, Class<T> clazz) {
        return GSON.fromJson(json, clazz);
    }

    /**
     * DESERIALIZATION: JSON File → Java Object (POJO)
     * Calling: fromJson(Reader, Class) = Deserialization
     */
    public static <T> T jsonFileToObject(String fileName, Class<T> clazz) {
        File file = new File(JSON_FOLDER + File.separator + fileName);
        try (FileReader reader = new FileReader(file)) {
            return GSON.fromJson(reader, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed: File → " + clazz.getSimpleName(), e);
        }
    }

    /**
     * DESERIALIZATION: JSON String → List<T>
     * Calling: fromJson(String, TypeToken) = Deserialization
     */
    public static <T> List<T> jsonStringToList(String json, Class<T> clazz) {
        Type listType = TypeToken.getParameterized(List.class, clazz).getType();
        return GSON.fromJson(json, listType);
    }

    /**
     * DESERIALIZATION: JSON String → Map<String, Object>
     */
    public static Map<String, Object> jsonStringToMap(String json) {
        Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
        return GSON.fromJson(json, mapType);
    }

    /**
     * DESERIALIZATION: API Response → Java Object (POJO)
     * Calling: fromJson() on response body = Deserialization
     */
    public static <T> T responseToObject(Response response, Class<T> clazz) {
        return GSON.fromJson(response.asString(), clazz);
    }

    /**
     * DESERIALIZATION: API Response → List<T>
     */
    public static <T> List<T> responseToList(Response response, Class<T> clazz) {
        Type listType = TypeToken.getParameterized(List.class, clazz).getType();
        return GSON.fromJson(response.asString(), listType);
    }

    // ── MIXED: Save API Response → File ──────────────────────────────────

    /**
     * DESERIALIZATION + SERIALIZATION:
     * Step 1: Response JSON String → JsonElement (Deserialization into tree)
     * Step 2: JsonElement → pretty JSON File    (Serialization)
     */
    public static void saveResponseAsJson(Response response, String fileName) {
        ensureFolderExists();
        // Step 1: Deserialize string → JsonElement (tree model)
        JsonElement jsonElement = JsonParser.parseString(response.asString());
        File file = new File(JSON_FOLDER + File.separator + fileName);
        try (FileWriter writer = new FileWriter(file)) {
            // Step 2: Serialize JsonElement → pretty file
            GSON.toJson(jsonElement, writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save response as JSON file", e);
        }
    }

    // ── JsonElement (Tree Model) Operations ──────────────────────────────

    /**
     * DESERIALIZATION: JSON String → JsonElement (tree navigation without POJO)
     * Calling: JsonParser.parseString() = Deserialization into tree
     */
    public static JsonElement toJsonElement(String json) {
        return JsonParser.parseString(json);
    }

    /**
     * DESERIALIZATION: Response → JsonElement
     */
    public static JsonElement responseToJsonElement(Response response) {
        return JsonParser.parseString(response.asString());
    }

    /**
     * Navigate JsonElement as JsonObject
     */
    public static JsonObject toJsonObject(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    /**
     * Navigate JsonElement as JsonArray
     */
    public static JsonArray toJsonArray(String json) {
        return JsonParser.parseString(json).getAsJsonArray();
    }

    // ── Utility ──────────────────────────────────────────────────────────

    private static void ensureFolderExists() {
        try {
            Files.createDirectories(Paths.get(JSON_FOLDER));
        } catch (IOException e) {
            throw new RuntimeException("Cannot create JSON output folder: " + JSON_FOLDER, e);
        }
    }
}
```

---

## 3. Complete Usage Examples

### 3a. Serialization Examples

```java
// ── BUILD THE POJO ────────────────────────────────────────────────────────
Customer customer = new Customer();
customer.setId(101);
customer.setName("John Doe");
customer.setEmail("john@example.com");
customer.setPhone("+1-555-0100");

// ── JACKSON: Serialization ────────────────────────────────────────────────

// Java Object → JSON String (Serialization)
String json = JacksonUtils.objectToJsonString(customer);
System.out.println(json);
// Output:
// {
//   "customer_id" : 101,
//   "full_name" : "John Doe",
//   "email" : "john@example.com",
//   "phone" : "+1-555-0100"
// }

// Java Object → JSON File (Serialization)
JacksonUtils.saveObjectAsJson(customer, "Customer.json");
// Creates: src/test/resources/JsonFileGenerated/Customer.json

// Java Object → byte[] (Serialization)
byte[] bytes = JacksonUtils.objectToBytes(customer);

// ── GSON: Serialization ───────────────────────────────────────────────────

String json = GsonUtils.objectToJsonString(customer);
GsonUtils.saveObjectAsJson(customer, "Customer.json");
```

### 3b. Deserialization Examples

```java
// ── JACKSON: Deserialization ──────────────────────────────────────────────

// JSON String → POJO (Deserialization)
String json = """
    {
        "customer_id": 101,
        "full_name": "John Doe",
        "email": "john@example.com"
    }
    """;

Customer customer = JacksonUtils.jsonStringToObject(json, Customer.class);
System.out.println(customer.getName()); // "John Doe"

// JSON File → POJO (Deserialization)
Customer fromFile = JacksonUtils.jsonFileToObject("Customer.json", Customer.class);

// JSON String → List<Customer> (Deserialization)
String jsonArray = "[{\"full_name\":\"Alice\"},{\"full_name\":\"Bob\"}]";
List<Customer> customers = JacksonUtils.jsonStringToList(jsonArray, Customer.class);
System.out.println(customers.size()); // 2

// ── GSON: Deserialization ─────────────────────────────────────────────────

Customer customer = GsonUtils.jsonStringToObject(json, Customer.class);
List<Customer> customers = GsonUtils.jsonStringToList(jsonArray, Customer.class);
```

### 3c. Auto Serialization — REST Assured Sends POJO

```java
// REST Assured AUTO-SERIALIZES the Customer POJO to JSON before sending
// You don't call objectMapper.writeValueAsString() manually
Customer newCustomer = new Customer();
newCustomer.setName("Jane Doe");
newCustomer.setEmail("jane@example.com");

Response response = given()
    .contentType(ContentType.JSON)
    .body(newCustomer)          // AUTO SERIALIZATION happens here
    .when()
    .post("/api/customers")
    .then()
    .statusCode(201)
    .extract().response();

// What REST Assured does internally:
// 1. Sees contentType = application/json
// 2. Sees body = Java Object (not String)
// 3. Calls configured Jackson/Gson to serialize: Customer → JSON String
// 4. Sets serialized JSON as the HTTP request body
```

### 3d. Auto Deserialization — REST Assured Returns POJO

```java
// REST Assured AUTO-DESERIALIZES the JSON response to Customer POJO
// You don't call objectMapper.readValue() manually

// Option 1: .as(Class)
Customer customer = given()
    .when()
    .get("/api/customers/101")
    .then()
    .statusCode(200)
    .extract()
    .as(Customer.class);       // AUTO DESERIALIZATION happens here

// Option 2: .body().as(Class)
Customer customer = given()
    .get("/api/customers/101")
    .then()
    .extract()
    .body()
    .as(Customer.class);

// Option 3: List response
List<Customer> customers = given()
    .get("/api/customers")
    .then()
    .statusCode(200)
    .extract()
    .body()
    .as(new TypeRef<List<Customer>>() {});

// What REST Assured does internally:
// 1. Receives JSON response body
// 2. Sees .as(Customer.class) call
// 3. Calls configured Jackson/Gson to deserialize: JSON String → Customer
// 4. Returns the populated POJO
```

### 3e. API Response → JSON File

```java
// SAVE RESPONSE TO FILE — both libraries (Deserialization + Serialization internally)
Response response = given()
    .when()
    .get("/api/customers/101")
    .then()
    .statusCode(200)
    .extract().response();

// Jackson: saves formatted JSON file
JacksonUtils.saveResponseAsJson(response, "GetCustomer_101.json");

// Gson: saves formatted JSON file
GsonUtils.saveResponseAsJson(response, "GetCustomer_101.json");

// File output (GetCustomer_101.json):
// {
//   "customer_id" : 101,
//   "full_name" : "John Doe",
//   "email" : "john@example.com",
//   "created_at" : "2024-01-15T10:30:00Z"
// }
```

### 3f. Response → POJO Then Assert

```java
// Full test flow: auto deserialize + assert on POJO fields
@Test
public void testGetCustomerById() {
    Customer customer = given()
        .pathParam("id", 101)
        .when()
        .get("/api/customers/{id}")
        .then()
        .statusCode(200)
        .extract()
        .as(Customer.class);  // auto deserialization

    // Assert on POJO fields — strongly typed, no JsonPath strings
    assertThat(customer.getId()).isEqualTo(101);
    assertThat(customer.getName()).isEqualTo("John Doe");
    assertThat(customer.getEmail()).endsWith("@example.com");
    assertThat(customer.getAddress()).isNotNull();
    assertThat(customer.getAddress().getCity()).isEqualTo("New York");
}
```

### 3g. JsonNode / JsonElement — When No POJO Exists

```java
// Sometimes response has no corresponding POJO — use tree model

// Jackson: navigate JSON tree with JsonNode
JsonNode node = JacksonUtils.responseToJsonNode(response);
String name     = node.get("full_name").asText();
int    id       = node.get("customer_id").asInt();
String city     = node.get("address").get("city").asText();
boolean active  = node.get("is_active").asBoolean();
int orderCount  = node.get("orders").size();

// Navigate array in tree:
node.get("orders").forEach(order ->
    System.out.println("Order: " + order.get("order_id").asText())
);

// Gson: navigate JSON tree with JsonObject/JsonElement
JsonObject obj  = GsonUtils.toJsonObject(response.asString());
String name     = obj.get("full_name").getAsString();
int id          = obj.get("customer_id").getAsInt();
JsonObject addr = obj.get("address").getAsJsonObject();
String city     = addr.get("city").getAsString();
JsonArray orders = obj.get("orders").getAsJsonArray();
orders.forEach(o -> System.out.println(o.getAsJsonObject().get("order_id").getAsString()));
```

---

## 4. Jackson vs Gson — Complete Comparison

| Feature                      | Jackson                                          | Gson                                           |
|------------------------------|--------------------------------------------------|------------------------------------------------|
| **Serialization method**     | `writeValueAsString()` / `writeValue()`          | `toJson()`                                     |
| **Deserialization method**   | `readValue()`                                    | `fromJson()`                                   |
| **Tree model (no POJO)**     | `JsonNode` via `readTree()`                      | `JsonElement` via `JsonParser.parseString()`   |
| **Field naming annotation**  | `@JsonProperty("field_name")`                    | `@SerializedName("field_name")`                |
| **Ignore field**             | `@JsonIgnore`                                    | `@Expose(serialize=false, deserialize=false)`  |
| **Skip null fields**         | `@JsonInclude(NON_NULL)`                         | `GsonBuilder.serializeNulls()` (default skips) |
| **Unknown fields**           | `@JsonIgnoreProperties(ignoreUnknown=true)`      | Gson ignores by default                        |
| **No-arg constructor**       | Required for deserialization                     | Not required (uses Unsafe)                     |
| **Custom serializer**        | `extends JsonSerializer<T>`                      | `implements JsonSerializer<T>`                 |
| **Generic List type**        | `constructCollectionType(List.class, T.class)`   | `TypeToken<List<T>>() {}.getType()`            |
| **REST Assured integration** | `ObjectMapperConfig.jackson2ObjectMapperFactory` | `ObjectMapperConfig.gsonObjectMapperFactory`   |
| **Spring Boot default**      | ✅ Yes                                            | ❌ No                                           |
| **Performance**              | Slightly faster                                  | Slightly slower on large objects               |
| **Recommendation**           | ✅ Enterprise standard                            | For projects already using Gson                |

---

## 5. Complete Serialization/Deserialization Reference

```
What method you call          → Is it Serialization or Deserialization?

JACKSON:
writeValueAsString(obj)       → SERIALIZATION   (Java → JSON String)
writeValue(file, obj)         → SERIALIZATION   (Java → JSON File)
writeValueAsBytes(obj)        → SERIALIZATION   (Java → byte[])
valueToTree(obj)              → SERIALIZATION   (Java → JsonNode tree)
readValue(string, Class)      → DESERIALIZATION (JSON String → Java)
readValue(file, Class)        → DESERIALIZATION (JSON File → Java)
readTree(string)              → DESERIALIZATION (JSON String → JsonNode)
treeToValue(node, Class)      → DESERIALIZATION (JsonNode → Java)

GSON:
toJson(obj)                   → SERIALIZATION   (Java → JSON String)
toJson(obj, writer)           → SERIALIZATION   (Java → File/Writer)
fromJson(string, Class)       → DESERIALIZATION (JSON String → Java)
fromJson(reader, Class)       → DESERIALIZATION (File/Reader → Java)
JsonParser.parseString(str)   → DESERIALIZATION (JSON String → JsonElement)

REST ASSURED:
.body(javaObject)             → AUTO SERIALIZATION   (POJO sent as request body)
.extract().as(Class)          → AUTO DESERIALIZATION (response JSON → POJO)
.extract().body().as(Class)   → AUTO DESERIALIZATION (response JSON → POJO)
response.asString()           → neither (just returns raw JSON string)
response.as(Class)            → AUTO DESERIALIZATION (response JSON → POJO)
```

---

## 6. Interview Questions — Full Answers

**Q1: What is serialization and deserialization? Give a concrete example.**
> Serialization is converting a Java object into a transferable/storable format — typically JSON or XML. Example:
> Customer customer = new Customer(1, "John")` → `{"customer_id":1,"full_name":"John"}`. 
> Deserialization is the reverse — converting JSON back into a Java object: `{"customer_id":1,"full_name":"John"}` → 
> `Customer` with `getId()=1`, `getName()="John"`. In REST API testing, serialization is used when sending request bodies (POJO → JSON), 
> and deserialization is used when asserting response content (JSON → POJO).

**Q2: When you call `readTree()` in Jackson, is that serialization or deserialization?**
> Deserialization. `readTree(jsonString)` converts a JSON string INTO a `JsonNode` tree — that's going from JSON format 
> into a Java object (the tree). The fact that the result is `JsonNode` (a tree model) rather than a plain POJO doesn't 
> change the direction. Similarly, `JsonParser.parseString()` in Gson is deserialization — it converts a JSON string into a 
> `JsonElement` Java object.

**Q3: What is auto serialization in REST Assured and how does it work?**
> Auto serialization means you pass a Java POJO directly to `.body()` and REST Assured automatically converts it to 
> JSON before sending the HTTP request. It works because REST Assured checks the `Content-Type` header — if it's 
> `application/json` and the body is a Java object (not a String), it uses the configured `ObjectMapper` (Jackson) or 
> `Gson` to serialize the object. You configure it once via `RestAssuredConfig.objectMapperConfig()`. 
> Without auto serialization, you'd have to manually call `objectMapper.writeValueAsString(pojo)` before every request.

**Q4: What is the difference between `response.asString()` and `response.as(Customer.class)`?**
> `response.asString()` returns the raw HTTP response body as a plain Java `String` — no parsing, no conversion. 
> It's not deserialization; it's just reading bytes as text. `response.as(Customer.class)` is **auto deserialization** — 
> REST Assured takes the response body JSON and uses Jackson/Gson to convert it into a populated `Customer` POJO. 
> Use `asString()` when you need the raw JSON (for logging, saving to file, or manual tree navigation). Use `as(Class)` 
> when you want strongly-typed assertions on POJO fields.

**Q5: Why do you need `@JsonProperty` or `@SerializedName`?**
> REST APIs often use `snake_case` field names (`customer_id`, `full_name`) while Java conventions use `camelCase` 
> (`customerId`, `fullName`). Without annotations, Jackson maps `customerId` ↔ `customerId` — it won't find `customer_id` 
> in the JSON and leaves the field null. `@JsonProperty("customer_id")` tells Jackson: "when serializing, write `customer_id`; 
> when deserializing, read `customer_id`". `@SerializedName("customer_id")` does the same for Gson. An alternative for Jackson 
> is `ObjectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)` globally.

**Q6: Jackson's `readTree()` vs `readValue()` — when to use which?**
> Use `readValue(json, Customer.class)` when you have a POJO class that maps the response — you get strongly-typed access 
> with IDE autocomplete and compile-time safety. Use `readTree(json)` when: (1) you don't have a POJO and don't want to 
> create one for a one-off test; (2) the response structure is highly dynamic; (3) you need to extract a single field from a 
> large response without mapping the whole thing. `JsonNode.get("field").asText()` is more flexible but less safe than a POJO.
