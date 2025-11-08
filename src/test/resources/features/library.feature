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
    Then "Hamlet" should be marked as CHECKED_OUT
    And the borrowing count should be 1
    And "Hamlet" is in the borrow list of alice

    When alice logs out
    And bob logs in
    Then they should see "Hamlet" as CHECKED_OUT

    When bob logs out
    And alice logs in
    And they return "Hamlet"
    Then "Hamlet" should be marked as AVAILABLE
    And the borrowing count should be 0
    And bob should see that "Hamlet" is AVAILABLE

  Scenario: Hold queue system with three users competing for the same book
    Given alice is currently borrowing "Hamlet"
    When bob logs in
    And they try to borrow "Hamlet"
    Then they should see "Hamlet" as CHECKED_OUT
    But they can place a hold on "Hamlet"
    And the hold count should be 1
    And they are position 1 in the "Hamlet" queue
    And bob logs out

    When charlie logs in
    And they try to borrow "Hamlet"
    Then they should see "Hamlet" as ON_HOLD
    But they can place a hold on "Hamlet"
    And the hold count should be 1
    And they are position 2 in the "Hamlet" queue
    And charlie logs out

    When alice logs in
    And they return "Hamlet"
    Then the borrowing count should be 0
    And bob should receive a notification that "Hamlet" is available
    And "Hamlet" should be reserved for bob
    And alice logs out

    When charlie logs in
    And they try to borrow "Hamlet"
    Then they should see "Hamlet" as ON_HOLD
    And charlie logs out

    When bob logs in
    And they borrow "Hamlet"
    Then the borrowing count should be 1
    And "Hamlet" should be marked as CHECKED_OUT
    And "Hamlet" is in the borrow list of bob
    And charlie is still in the hold queue for "Hamlet"

  Scenario: Interaction between borrowing limits and holds
    Given alice is currently borrowing "Hamlet"
    And alice is currently borrowing "1984"
    And alice is currently borrowing "Jane Eyre"
    And bob is currently borrowing "The Hobbit"

    When alice logs in
    And they try to borrow "The Hobbit"
    Then they are at the borrowing limit
    And they should see "The Hobbit" as CHECKED_OUT
    But they can place a hold on "The Hobbit"
    And they are position 1 in the "The Hobbit" queue
    And alice logs out

    When bob logs in
    And they return "The Hobbit"
    Then the borrowing count should be 0
    And alice should receive a notification that "The Hobbit" is available
    And "The Hobbit" should be reserved for alice
    And bob logs out

    When alice logs in
    And they return "Hamlet"
    Then the borrowing count should be 2

    When they borrow "The Hobbit"
    Then "The Hobbit" should be marked as CHECKED_OUT
    And "The Hobbit" is in the borrow list of alice
    And they are at the borrowing limit

  Scenario: Users have no borrowed books
    Given alice logs in
    And the borrowing count should be 0
    When they try to return "Hamlet"
    Then the borrowing count should be 0
    And the borrow list should be empty
    And all books should be available

    When bob logs in
    Then the borrowing count should be 0
    And the borrow list should be empty
    And all books should be available