package steps;

import org.example.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.But;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class LibrarySteps {

    private LibrarySystem system;
    private boolean result;

    @Given("the library is initialized")
    public void the_library_is_initialized() {
        system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();
    }

    @Given("{string} logs in with password {string}")
    public void user_logs_in(String username, String password) {
        system.authenticate(username, password);
        assertEquals(username, system.getCurrentBorrower().getUsername(), "Expected result to be " + username + " but got " + system.getCurrentBorrower().getUsername());
        assertEquals(password, system.getCurrentBorrower().getPassword(), "Expected result to be " + password + " but got " + system.getCurrentBorrower().getPassword());

    }

    @When("they borrow {string}")
    public void user_borrows_book(String title) {
        result = system.borrowBook(title);
    }

    @Then("the borrow on {string} should be successful")
    public void borrow_is_successful(String title) {
        assertTrue(result);
        Book b = system.getInit().initializeLibrary().findByTitle(title);
        assertTrue(system.getCurrentBorrower().getBooksBorrowed().contains(b));
        assertTrue(system.getCurrentBorrower().hasBorrowed(b));
    }

    @Then("the borrow on {string} should be unsuccessful")
    public void borrow_is_unsuccessful(String title) {
        assertFalse(result);
        Book b = system.getInit().initializeLibrary().findByTitle(title);
        assertFalse(system.getCurrentBorrower().getBooksBorrowed().contains(b));
    }

    @Then("{string} should be marked as {string}")
    public void book_status(String title, String status) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(status, b.getStatus().toString());
    }

    @When("{string} logs out")
    public void user_logs_out(String username) {
        system.logout();
        Borrower b = system.getCurrentBorrower();
        assertNull(b, username + " logged out, expected result is null and got " + b);
    }

    @Then("they should see {string} as {string}")
    public void user_sees_book_status(String title, String status) {
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(status, b.getStatus().toString());
    }

    @When("they return {string}")
    public void user_returns_book(String title) {
        result = system.returnBook(title);
    }

    @Then("the return on {string} should be successful")
    public void return_is_successful(String title) {
        assertTrue(result);
        Book b = system.getInit().initializeLibrary().findByTitle(title);
        assertFalse(system.getCurrentBorrower().getBooksBorrowed().contains(b));
    }

    @Then("the return on {string} should be unsuccessful")
    public void return_is_unsuccessful(String title) {
        assertFalse(result, system.getCurrentBorrower().getUsername() + " should not be able to return " + title);
    }

    @Then("{string} should see that {string} is {string}")
    public void other_user_sees_book_available(String username, String title, String status) {
        Borrower tempUser = system.getInit().findByUsername(username);
        system.authenticate(tempUser.getUsername(), tempUser.getPassword());
        Book b = system.getInit().getCatalogue().findByTitle(title);
        assertEquals(status, b.getStatus().toString());
    }

    @Given("{string} is currently borrowing {string}")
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
        result = system.borrowBook(title);
    }

    @But("they can place a hold on {string}")
    public void user_places_hold(String title) {
        Book book = system.getInit().getCatalogue().findByTitle(title);
        result = system.holdBook(book);
    }

    @Then("the hold on {string} should be successful")
    public void hold_is_successful(String title) {
        assertTrue(result, system.getCurrentBorrower().getUsername() + " should be able to place a hold");
        Book b = system.getInit().initializeLibrary().findByTitle(title);
        assertTrue(system.getCurrentBorrower().hasHold(b));
        assertTrue(system.getCurrentBorrower().getBookHolds().contains(b));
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

    @Then("{string} should receive a notification that {string} is available")
    public void user_receives_notification(String username, String title) {
        Borrower tempUser = system.getInit().findByUsername(username);
        system.authenticate(tempUser.getUsername(), tempUser.getPassword());
        assertNotNull(tempUser.getMessage(), username + " notification: " + tempUser.getMessage());
        assertTrue(tempUser.getMessage().contains(title));
    }

    @Then("{string} should be reserved for {string}")
    public void book_is_reserved_for_user(String title, String username){
        Book book = system.getInit().initializeLibrary().findByTitle(title);
        Borrower reserved = book.getReserved();
        Borrower b = system.getInit().findByUsername(username);
        assertEquals(b, reserved);
    }

    @Then("{string} is still in the hold queue for {string}")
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

    @Then("the borrowing capacity should be {int}")
    public void user_borrowing_capacity(int capacity){
        Borrower b = system.getCurrentBorrower();
        int count = b.getBorrowCount();
        assertEquals(capacity, 3-count);
    }

    @When("they try to return {string}")
    public void user_tries_to_return_book(String title){
        result = system.returnBook(title);
//        assertFalse(success, system.getCurrentBorrower().getUsername() + " should not be able to return " + title);
    }

    @Then("the borrow list should be empty")
    public void borrow_list_empty(){
        Borrower b = system.getCurrentBorrower();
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

    @Then("the hold count should be {int}")
    public void user_hold_count(int count){
        Borrower b = system.getCurrentBorrower();
        assertEquals(count, b.getBookHolds().size());
    }

    @Then("{string} is in the borrow list of {string}")
    public void in_user_borrows(String title, String username) {
        Borrower b = system.getInit().findByUsername(username);
        Book book = system.getInit().initializeLibrary().findByTitle(title);
        assertTrue(b.hasBorrowed(book));
    }
}
