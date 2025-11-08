package steps;

import org.example.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class LibrarySteps {

    private LibrarySystem system;

    @Given("the library is initialized")
    public void the_library_is_initialized() {
        system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();
    }

    @Given("has a book titled {string}")
    public void the_library_has_book(String title) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(title, b.getTitle());
    }

    @Given("{word} logs in")
    public void user_logs_in(String username) {
        Borrower b = system.getInit().findByUsername(username);
        system.authenticate(b.getUsername(), b.getPassword());
        assertEquals(b, system.getCurrentBorrower(), "Expected result to be " + b + " but got " + system.getCurrentBorrower());
    }

    @When("they borrow {string}")
    public void user_borrows_book(String title) {
        boolean success = system.borrowBook(title);
        assertTrue(success);
    }

    @Then("{string} should be marked as checked out")
    public void book_should_be_checked_out(String title) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(Book.Status.CHECKED_OUT,b.getStatus());
        assertTrue(system.getCurrentBorrower().hasBorrowed(b));
    }

    @When("{word} logs out")
    public void user_logs_out(String username) {
        system.logout();
        Borrower b = system.getCurrentBorrower();
        assertNull(b, username + " logged out, expected result is null and got " + b);
    }

    @Then("they should see {string} as checked out")
    public void user_sees_book_checked_out(String title) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(Book.Status.CHECKED_OUT,b.getStatus());
    }

    @When("they return {string}")
    public void user_returns_book(String title) {
        boolean success = system.returnBook(title);
        assertTrue(success);
    }

    @Then("{string} should be marked as available")
    public void book_should_be_available(String title) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(Book.Status.AVAILABLE, b.getStatus());
    }

    @Then("{word} should see {string} as available")
    public void other_user_sees_book_available(String username, String title) {
        Borrower tempUser = system.getInit().findByUsername(username);
        system.authenticate(tempUser.getUsername(), tempUser.getPassword());
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(Book.Status.AVAILABLE, b.getStatus());
    }

    @Given("{word} is currently borrowing {string}")
    public void user_is_the_current_borrower(String username, String title) {
        Borrower b = system.getInit().findByUsername(username);
        system.authenticate(b.getUsername(), b.getPassword());
        boolean success = system.borrowBook(title);
        Book book = system.getInit().getCatalogue().findByTitle(title);
        assertTrue(success);
        assertTrue(b.getBooksBorrowed().contains(book));
    }

    @When("they try to borrow {string}")
    public void user_tries_to_borrow_book(String title){
        boolean success = system.borrowBook(title);
        assertFalse(success, system.getCurrentBorrower().getUsername() + " should not be able to borrow " + title);
    }

    @Then("they place a hold on {string}")
    public void user_places_hold(String title) {
        Book book = system.getInit().getCatalogue().findByTitle(title);
        boolean success = system.holdBook(book);
        assertTrue(success, system.getCurrentBorrower().getUsername() + " should be able to place a hold on " + title);
        assertFalse(book.getHoldQueue().isEmpty());
        assertTrue(book.getHoldQueue().contains(system.getCurrentBorrower()));
    }

    @Then("they are position {int} in the {string} queue")
    public void user_position_in_queue(int position, String title) {
        Book book = system.getInit().getCatalogue().findByTitle(title);
        Borrower b = system.getCurrentBorrower();
        assertFalse(book.getHoldQueue().isEmpty());

        ArrayList<Borrower> queueList = new ArrayList<>(book.getHoldQueue());
        int actualPosition = queueList.indexOf(b) + 1;
        assertEquals(position, actualPosition,b.getUsername() + " should be at position " + position + " in the hold queue for " + title);
    }

    @Then("they should see {string} as on hold")
    public void user_sees_book_on_hold(String title) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(Book.Status.ON_HOLD,b.getStatus());
    }

    @Then("{word} should receive a notification that {string} is available")
    public void user_receives_notification(String username, String title) {
        Borrower tempUser = system.getInit().findByUsername(username);
        system.authenticate(tempUser.getUsername(), tempUser.getPassword());
//        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertNotNull(tempUser.getMessage(), username + " notification: " + tempUser.getMessage());
    }

    @Then("{string} should be reserved for {word}")
    public void book_is_reserved_for_user(String title, String username){
        Book book = system.getInit().initializeLibrary().findByTitle(title);
        Borrower reserved = book.getReserved();
        Borrower b = system.getInit().findByUsername(username);
        assertEquals(b, reserved);
    }

    @Then("{word} is still in the hold queue for {string}")
    public void user_is_in_hold_queue(String username, String title){
        Book book = system.getInit().initializeLibrary().findByTitle(title);
        Borrower tempUser = system.getInit().findByUsername(username);
        assertTrue(book.getHoldQueue().contains(tempUser));
        assertTrue(tempUser.getBookHolds().contains(book));
    }

    @Then("they are at the borrowing limit")
    public void user_at_borrowing_limit(){
        Borrower b = system.getCurrentBorrower();
        assertEquals(3, b.getBorrowCount());
    }

    @Then("the borrowing count should be {int}")
    public void user_borrowing_count(int capacity){
        Borrower b = system.getCurrentBorrower();
        assertEquals(capacity, b.getBorrowCount());
    }

    @When("they try to return {string}")
    public void user_tries_to_return_book(String title){
        boolean success = system.returnBook(title);
        assertFalse(success, system.getCurrentBorrower().getUsername() + " should not be able to return " + title);
    }

    @Then("the borrow list should be empty")
    public void borrow_list_empty(){
        Borrower b = system.getCurrentBorrower();;
        ArrayList<Book> borrowList = b.getBooksBorrowed();
        assertTrue(borrowList.isEmpty());
    }

    @Then("all books should be available")
    public void all_books_available(){
        int availCount = 0;
        for (int i = 0; i < system.getInit().getCatalogue().getCatalogueSize(); i++) {
            Book b = system.getInit().getCatalogue().getBook(i);
            assertEquals(Book.Status.AVAILABLE, b.getStatus(), b.getTitle() + " should be available");
            availCount++;
        }

        assertEquals(20, availCount);
    }
}
