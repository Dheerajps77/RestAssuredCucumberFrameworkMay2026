Feature: Authentication Tests
  As a user
  I want to authenticate with the API
  So that I can access protected resources

  @smoke @auth
  Scenario: Login with valid credentials
    Given I have valid login credentials
    When I login to the system
    Then the response status code should be 200
    And the response should contain a valid token

  @regression @auth
  Scenario: Login with invalid credentials should fail
    Given I have invalid login credentials
    When I login to the system
    Then the response status code should be 401
    And the response should contain an error message

  @regression @auth
  Scenario: Token refresh should provide new token
    Given I am authenticated
    When I refresh the token
    Then the response status code should be 200
    And the response should contain a new token