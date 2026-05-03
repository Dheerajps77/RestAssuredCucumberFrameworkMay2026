Feature: Order API Tests
  As a user
  I want to manage orders through the API
  So that I can perform order operations

  @smoke @order_api
  Scenario: Create a new order
    Given I have order details with userId 1 and status "PENDING"
    When I create the order
    Then the response status code should be 201
    And the response should contain the order data

  @regression @order_api
  Scenario: Get order by ID
    Given I have created an order
    When I fetch the order
    Then the response status code should be 200
    And the response should contain the order data

  @regression @order_api
  Scenario: Update order status
    Given I have an existing order
    When I update the order status to "SHIPPED"
    Then the response status code should be 200
    And the order status should be "SHIPPED"

  @regression @order_api
  Scenario: Delete order
    Given I have an existing order
    When I delete the order
    Then the response status code should be 204

  @regression @order_api
  Scenario: Get all orders
    When I fetch all orders
    Then the response status code should be 200
    And the response should have content type JSON