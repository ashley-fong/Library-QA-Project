Feature: Managing books in a library system

  As a registered library user
  I want to borrow and return books
  So that the system can manage book availability across multiple users

  Background:
    Given the library is initialized
    And has a book titled "Hamlet"

  Scenario: Borrow-return cycle with two users and one book
    Given alice logs in
    When they borrow "Hamlet"
    Then "Hamlet" should be marked as checked out

    When alice logs out
    And bob logs in
    Then they should see "Hamlet" as checked out
#
    When bob logs out
    And alice logs in
    And they return "Hamlet"
    Then "Hamlet" should be marked as available
    And bob should see "Hamlet" as available

  Scenario: Hold queue system with three users competing for the same book
    Given alice is currently borrowing "Hamlet"
    When bob logs in
    And they try to borrow "Hamlet"
    Then they should see "Hamlet" as checked out
    And they place a hold on "Hamlet"
    And they are position 1 in the "Hamlet" queue
    And bob logs out

    When charlie logs in
    And they try to borrow "Hamlet"
    Then they should see "Hamlet" as on hold
    And they place a hold on "Hamlet"
    And they are position 2 in the "Hamlet" queue
    And charlie logs out

    When alice logs in
    And they return "Hamlet"
    Then bob should receive a notification that "Hamlet" is available
    And "Hamlet" should be reserved for bob
    And alice logs out

    When charlie logs in
    And they try to borrow "Hamlet"
    Then they should see "Hamlet" as on hold
    And charlie logs out

    When bob logs in
    And they borrow "Hamlet"
    Then "Hamlet" should be marked as checked out
    And charlie is still in the hold queue for "Hamlet"

  Scenario: Interaction between borrowing limits and holds
