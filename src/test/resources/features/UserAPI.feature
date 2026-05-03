Feature: User API Tests
  As a tester
  I want to test User API endpoints
  So that I can validate user management functionality

  Background:
    Given I have a base URI for the API

  @smoke @user_api
  Scenario: Create a new user successfully
    Given I create a new user with firstName "John", lastName "Doe", email "john.doe@example.com", and username "johndoe"
    When I create the user
    Then the response status code should be 201
    And the response should contain the user data
    And the response should have content type JSON

  @smoke @user_api @regression
  Scenario: Create user with random data
    Given I create a user with random data
    When I create the user
    Then the response status code should be 201
    And the response should contain the user data

  @regression @user_api
  Scenario: Get user by ID
    Given I create a new user with firstName "Jane", lastName "Smith", email "jane.smith@example.com", and username "janesmith"
    When I create the user
    And I fetch the created user
    Then the response status code should be 200
    And the response should contain the user data
    And the user email should be "jane.smith@example.com"

  @regression @user_api
  Scenario: Update user details
    Given I create a new user with firstName "Bob", lastName "Wilson", email "bob.wilson@example.com", and username "bobwilson"
    When I create the user
    And I update the user with firstName "Robert" and lastName "Wilson"
    Then the response status code should be 200
    And the user firstName should be "Robert"

  @regression @user_api
  Scenario: Delete user
    Given I create a new user with firstName "Alice", lastName "Brown", email "alice.brown@example.com", and username "alicebrown"
    When I create the user
    And I delete the user
    Then the response status code should be 204

  @regression @user_api
  Scenario: Get all users
    When I fetch all users
    Then the response status code should be 200
    And the response should have content type JSON

  @data_driven @user_api
  Scenario Outline: Create user with various data
    Given I create a new user with firstName "<firstName>", lastName "<lastName>", email "<email>", and username "<username>"
    When I create the user
    Then the response status code should be 201
    And the user email should be "<email>"

    Examples:
      | firstName | lastName | email                  | username    |
      | John      | Doe      | john.doe@example.com   | johndoe     |
      | Jane      | Smith    | jane.smith@example.com | janesmith   |
      | Bob       | Johnson  | bob.johnson@example.com| bobjohnson  |