Feature: User Management in OrangeHRM

  Scenario: Add and delete a user
    Given I am logged in as Admin
    When I navigate to Admin page
    And I add a new user with random username
    Then the user count should increase by 1
    When I search for the new user
    And I delete the new user
    Then the user count should decrease by 1
