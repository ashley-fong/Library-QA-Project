package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class LibraryTest {

    @Test
    @DisplayName("Check library catalogue size is 20")
    void RESP_01_test_01(){
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();

        int size = catalogue.getCatalogueSize();

        assertEquals(20, size);
    }

    @Test
    @DisplayName("Check library catalogue for valid book - Great Gatsby.")
    void RESP_01_test_02(){

        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();

        Book book = catalogue.getBook(0);
        String title = book.getTitle();
        assertEquals("Great Gatsby",title);
    }

    @Test
    @DisplayName("Check borrower accounts size is 3")
    void RESP_02_test_01(){
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        int size = system.getInit().getAccountSize();
        assertEquals(3, size);
    }

    @Test
    @DisplayName("Check borrower accounts for valid username - ashahlee")
    void RESP_02_test_02() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();
        Borrower borrower = system.getInit().getBorrower(0);

        String un = borrower.getUsername();
        assertEquals("ashahlee", un);
    }

    @Test
    @DisplayName("Check borrower accounts for valid password - password123")
    void RESP_02_test_03() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();
        Borrower borrower = system.getInit().getBorrower(0);

        String pw = borrower.getPassword();
        assertEquals("password123", pw);
    }

    @Test
    @DisplayName("Valid login returns true")
    void RESP_03_test_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        boolean result = system.authenticate("ashahlee", "password123");
        assertTrue(result);
    }

    @Test
    @DisplayName("Invalid login returns false")
    void RESP_03_test_02() {
        LibrarySystem system = new LibrarySystem();

        boolean result = system.authenticate("ashahlee", "password");
        assertFalse(result);

    }

    @Test
    @DisplayName("Invalid login returns authentication error")
    void RESP_03_test_03() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        Scanner input = new Scanner("ashahlee\npassword\nashahlee\npassword123");
        StringWriter output = new StringWriter();
        system.welcome(input, new PrintWriter(output));

        assertTrue(output.toString().contains("Authentication failed. Please try again."));
    }

    @Test
    @DisplayName("Valid login creates session for borrower")
    void RESP_04_test_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        boolean result = system.authenticate("ashahlee", "password123");
        assertTrue(result);

        Borrower current = system.getCurrentBorrower();
        assertNotNull(current);
        assertEquals("ashahlee", current.getUsername());
    }

    @Test
    @DisplayName("Invalid login does not create session for borrower")
    void RESP_04_test_02() {
        LibrarySystem system = new LibrarySystem();

        boolean result = system.authenticate("ashahlee", "password");
        assertFalse(result);

        Borrower current = system.getCurrentBorrower();
        assertNull(current);
    }

    @Test
    @DisplayName("Borrower session is maintained until logout")
    void RESP_04_test_03() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        boolean result = system.authenticate("ashahlee", "password123");
        assertTrue(result);

        Borrower current = system.getCurrentBorrower();
        assertNotNull(current);
        assertEquals("ashahlee", current.getUsername());
        Scanner input = new Scanner("\n");
        StringWriter output = new StringWriter();

        system.logout(input, new PrintWriter(output));
        assertEquals(null, system.getCurrentBorrower());
    }

    @Test
    @DisplayName("Check that held book is returned and now available")
    void RESP_05_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book = catalogue.getBook(0);
        book.setStatus(Book.Status.AVAILABLE);

        borrower.addBookHold(book);

        ArrayList<Book> availableBooks = catalogue.getAvailableBooks(borrower);
        Book.Status available = availableBooks.get(0).getStatus();

        assertEquals(Book.Status.AVAILABLE, available);

    }

    @Test
    @DisplayName("Check that held book is not available yet")
    void RESP_05_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book = catalogue.getBook(1);
        book.setStatus(Book.Status.ON_HOLD);

        borrower.addBookHold(book);

        ArrayList<Book> availableBooks = catalogue.getAvailableBooks(borrower);
        assertNull(availableBooks);

    }

    @Test
    @DisplayName("Check that only available books will be shown (when one is available and one isnt")
    void RESP_05_test_03() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        Book book2 = catalogue.getBook(1);
        book2.setStatus(Book.Status.AVAILABLE);

        borrower.addBookHold(book1);
        borrower.addBookHold(book2);

        ArrayList<Book> availableBooks = catalogue.getAvailableBooks(borrower);

        assertEquals(1, availableBooks.size());
        assertEquals("Hunger Games", availableBooks.get(0).getTitle());

    }

    @Test
    @DisplayName("Display correct book details for held books")
    void RESP_06_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        Book book2 = catalogue.getBook(1);
        book2.setStatus(Book.Status.AVAILABLE);

        borrower.addBookHold(book1);
        borrower.addBookHold(book2);

        ArrayList<Book> heldBooks = borrower.getBookHolds();

        assertEquals(2, heldBooks.size());
        assertEquals("Great Gatsby", heldBooks.get(0).getTitle());
        assertEquals(Book.Status.CHECKED_OUT, heldBooks.get(0).getStatus());
        assertEquals("Hunger Games", heldBooks.get(1).getTitle());
        assertEquals(Book.Status.AVAILABLE, heldBooks.get(1).getStatus());

    }

    @Test
    @DisplayName("Display book details when there are no held books")
    void RESP_06_test_02() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        ArrayList<Book> heldBooks = borrower.getBookHolds();

        assertEquals(0, heldBooks.size());
        assertTrue(heldBooks.isEmpty());

    }

    @Test
    @DisplayName("Display operations to user")
    void RESP_07_test_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");

        Scanner input = new Scanner("3\n \n");
        StringWriter output = new StringWriter();

        system.chooseOperations(input, new PrintWriter(output));
        output.flush();

        assertTrue(output.toString().contains("Borrow book"));
        assertTrue(output.toString().contains("Return book"));
        assertTrue(output.toString().contains("Logout"));

    }

    @Test
    @DisplayName("Display current book count to user (2)")
    void RESP_08_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        Book book2 = catalogue.getBook(1);
        book2.setStatus(Book.Status.AVAILABLE);

        borrower.addBooksBorrowed(book1);
        borrower.addBooksBorrowed(book2);

        int bookCount = borrower.getBorrowCount();
        assertEquals(2, bookCount);

    }

    @Test
    @DisplayName("Display current book count to user (0)")
    void RESP_08_test_02() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        int bookCount = borrower.getBorrowCount();
        assertEquals(0, bookCount);

    }

    @Test
    @DisplayName("Display library collection to user (all available)")
    void RESP_09_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");

        boolean allAvailable = true;
        for (int i = 0; i == catalogue.getCatalogueSize(); i++) {
            if (catalogue.getBook(i).getStatus() == Book.Status.CHECKED_OUT) {
                allAvailable = false;
            }
        }
        assertTrue(allAvailable);
    }

    @Test
    @DisplayName("Display library collection to user (those not available have due date)")
    void RESP_09_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();

        system.authenticate("ashahlee", "password123");

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        Book book2 = catalogue.getBook(2);
        book2.setStatus(Book.Status.CHECKED_OUT);
        book2.setDueDate(LocalDate.now());

        for (int i = 0; i == catalogue.getCatalogueSize(); i++) {
            if (catalogue.getBook(i).getStatus() == Book.Status.CHECKED_OUT) {
                assertNotNull(catalogue.getBook(i).getDueDate());
            } else {
                assertNull(catalogue.getBook(i).getDueDate());
            }
        }
    }

    @Test
    @DisplayName("Display library collection to user (mix of available, checked out, and on hold)")
    void RESP_09_test_03() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        Book book2 = catalogue.getBook(2);
        book2.setStatus(Book.Status.CHECKED_OUT);
        book2.setDueDate(LocalDate.now());

        Book book3 = catalogue.getBook(3);
        borrower.addBookHold(book3);
        book3.setStatus(Book.Status.ON_HOLD);
        book3.setDueDate(LocalDate.now());

        for (int i = 0; i == catalogue.getCatalogueSize(); i++) {
            if (catalogue.getBook(i).getStatus() == Book.Status.CHECKED_OUT || catalogue.getBook(i).getStatus() == Book.Status.ON_HOLD) {
                assertNotNull(catalogue.getBook(i).getDueDate());
            } else {
                assertNull(catalogue.getBook(i).getDueDate());
            }
        }
    }

    @Test
    @DisplayName("User selects available book to borrow")
    void RESP_10_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        Book book2 = catalogue.getBook(1);
        Book book3 = catalogue.getBook(2);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());

        Book book4 = catalogue.getBook(3);
        borrower.addBookHold(book3);
        book4.setStatus(Book.Status.ON_HOLD);
        book4.setDueDate(LocalDate.now());

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        StringWriter output = new StringWriter();
        assertEquals(Book.Status.AVAILABLE, book2.getStatus());

        system.borrowBooks(title, new PrintWriter(output));

    }

    @Test
    @DisplayName("User selects unavailable book to borrow")
    void RESP_10_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        Book book2 = catalogue.getBook(1);
        Book book3 = catalogue.getBook(2);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());

        Book book4 = catalogue.getBook(3);
        borrower.addBookHold(book3);
        book4.setStatus(Book.Status.ON_HOLD);
        book4.setDueDate(LocalDate.now());

        Scanner title = new Scanner("The Maze Runner\n \n \n");
        StringWriter output = new StringWriter();
        assertEquals(Book.Status.CHECKED_OUT, book3.getStatus());

        system.borrowBooks(title, new PrintWriter(output));

    }

    @Test
    @DisplayName("Book is unavailable - offer hold")
    void RESP_11_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        // checked out by current
        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        // checked out by other
        Book book3 = catalogue.getBook(2);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());
        // alr on hold by curr
        Book book4 = catalogue.getBook(3);
        borrower.addBookHold(book4);
        book4.setStatus(Book.Status.ON_HOLD);
        book4.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("The Maze Runner\n \n \n 3\n\n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("This book is unavailable - you can place a hold"));
    }

    @Test
    @DisplayName("Book is unavailable - user already has hold")
    void RESP_11_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        // checked out by current
        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        // checked out by other
        Book book3 = catalogue.getBook(2);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());
        // alr on hold by curr
        Book book4 = catalogue.getBook(3);
        borrower.addBookHold(book4);
        book4.setStatus(Book.Status.ON_HOLD);
        book4.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Divergent\n \n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("You already have a hold on this book"));
    }

    @Test
    @DisplayName("Book is unavailable - user has book borrowed")
    void RESP_11_test_03() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        // checked out by current
        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        // checked out by other
        Book book3 = catalogue.getBook(2);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());
        // alr on hold by curr
        Book book4 = catalogue.getBook(3);
        borrower.addBookHold(book3);
        book4.setStatus(Book.Status.ON_HOLD);
        book4.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Great Gatsby\n \n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("You already have this book checked out"));
    }

    @Test
    @DisplayName("Book is available - user at limit")
    void RESP_11_test_04() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        Book book3 = catalogue.getBook(2);
        borrower.addBooksBorrowed(book3);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());
        Book book4 = catalogue.getBook(3);
        borrower.addBooksBorrowed(book3);
        book4.setStatus(Book.Status.CHECKED_OUT);
        book4.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("You are at the borrowing limit - you can place a hold"));
    }

    @Test
    @DisplayName("Book is unavailable - user places a hold")
    void RESP_11_test_05() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        // checked out by current
        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        // checked out by other
        Book book3 = catalogue.getBook(2);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());
        // alr on hold by curr
        Book book4 = catalogue.getBook(3);
        borrower.addBookHold(book4);
        book4.setStatus(Book.Status.ON_HOLD);
        book4.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("The Maze Runner\n \n \n \n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("This book is unavailable - you can place a hold"));

        assertEquals(2, system.getCurrentBorrower().getBookHolds().size());
        assertEquals(1, book3.holdQueue.size());
    }

    @Test
    @DisplayName("User is eligible to borrow book (has space)")
    void RESP_12_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        Book book3 = catalogue.getBook(2);
        borrower.addBooksBorrowed(book3);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());

        assertEquals(2, borrower.getBorrowCount());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertEquals(3, borrower.getBorrowCount());
        assertTrue(output.toString().contains("currently borrowed"));
        assertTrue(output.toString().contains("book is available"));

    }

    @Test
    @DisplayName("User is not eligible (at max borrowing limit)")
    void RESP_12_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);
        Book book3 = catalogue.getBook(2);
        borrower.addBooksBorrowed(book3);
        book3.setStatus(Book.Status.CHECKED_OUT);
        book3.setDueDate(LocalDate.now());
        Book book4 = catalogue.getBook(3);
        borrower.addBooksBorrowed(book4);
        book4.setStatus(Book.Status.CHECKED_OUT);
        book4.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertEquals(3, borrower.getBorrowCount());
        assertTrue(output.toString().contains("You are at the borrowing limit"));
    }

    @Test
    @DisplayName("Book has correct due date (14 days from current)")
    void RESP_13_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        LocalDate due = LocalDate.now().plusDays(14);

        assertTrue(output.toString().contains("currently borrowed"));
        assertTrue(output.toString().contains("book is available"));
        assertEquals(due, book2.getDueDate());
    }

    @Test
    @DisplayName("Book has been updated to checked out and with correct due date")
    void RESP_14_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));
        LocalDate due = LocalDate.now().plusDays(14);

        assertTrue(output.toString().contains("currently borrowed"));
        assertTrue(output.toString().contains("book is available"));
        assertEquals(Book.Status.CHECKED_OUT, book2.getStatus());
        assertEquals(due, book2.getDueDate());

    }

    @Test
    @DisplayName("Borrower has been updated to have book in borrowed list")
    void RESP_14_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("currently borrowed"));
        assertTrue(output.toString().contains("book is available"));
        assertEquals(2, borrower.getBorrowCount());
        assertTrue(borrower.hasBorrowed(book2));

    }

    @Test
    @DisplayName("System displays borrow confirmation with due date")
    void RESP_15_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        LocalDate due = LocalDate.now().plusDays(14);

        assertTrue(output.toString().contains("currently borrowed"));
        assertTrue(output.toString().contains("book is available"));
        assertTrue(output.toString().contains("Borrowing confirmed"));
        assertTrue(output.toString().contains(due.toString()));

    }

    @Test
    @DisplayName("System returns user to operations menu after borrow confirmation")
    void RESP_16_test_01()  {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());
        // avail
        Book book2 = catalogue.getBook(1);

        StringWriter output = new StringWriter();

        Scanner title = new Scanner("Hunger Games\n \n \n 3\n \n");
        system.borrowBooks(title, new PrintWriter(output));

        assertTrue(output.toString().contains("currently borrowed"));
        assertTrue(output.toString().contains("book is available"));
        assertTrue(output.toString().contains("Borrowing confirmed"));

        Scanner input = new Scanner("3\n \n");

        system.chooseOperations(input, new PrintWriter(output));

        String out = output.toString();
        assertTrue(out.contains("Borrow book"));
        assertTrue(out.contains("Return book"));
        assertTrue(out.contains("Logout"));
    }

    @Test
    @DisplayName("System presents borrower with currently borrowed books (1)")
    void RESP_17_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("\n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));
    }

    @Test
    @DisplayName("Borrower does not have any currently borrowed books")
    void RESP_17_test_02() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
//        system.getCurrentBorrower();

        StringWriter output = new StringWriter();

        Scanner input = new Scanner("\n");

        assertFalse(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("no books currently borrowed"));

    }

    @Test
    @DisplayName("Borrower selects a book that they are currently borrowing")
    void RESP_18_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));

    }

    @Test
    @DisplayName("System updates library and borrower account for the selected book")
    void RESP_18_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));
        assertEquals(Book.Status.AVAILABLE, book1.getStatus());
        assertEquals(0, borrower.getBorrowCount());
        assertNull(book1.getDueDate());
    }

    @Test
    @DisplayName("Borrower selects a book/enters a title they are not currently borrowing")
    void RESP_18_test_03() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Hunger Games");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("not currently borrowed"));

    }

    @Test
    @DisplayName("Returned book has a hold")
    void RESP_19_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        Borrower b2 = system.getInit().getBorrower(1);
        book1.holdQueue.add(b2);

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertEquals(1, book1.holdQueue.size());
        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));

    }

    @Test
    @DisplayName("Returned book with hold is reserved for next in queue")
    void RESP_19_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        Borrower b2 = system.getInit().getBorrower(1);
        book1.holdQueue.add(b2);

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));
        assertEquals(b2, book1.getReserved());

    }

    @Test
    @DisplayName("Next borrower in queue receives message about book")
    void RESP_19_test_03() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        Borrower b2 = system.getInit().getBorrower(1);
        book1.holdQueue.add(b2);

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));
        assertEquals("Great Gatsby by F. Scott FitzGerald is available for you to borrow.", b2.getMessage());

    }

    @Test
    @DisplayName("System and borrower acknowledge return")
    void RESP_20_test_01() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        Borrower b2 = system.getInit().getBorrower(1);
        book1.holdQueue.add(b2);

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Great Gatsby"));
        assertTrue(output.toString().contains("Return confirmed!"));
        assertTrue(output.toString().contains("Press Enter to acknowledge completion."));

    }

    @Test
    @DisplayName("System returns to operations after return")
    void RESP_20_test_02() {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
        Borrower borrower = system.getCurrentBorrower();

        Book book1 = catalogue.getBook(0);
        borrower.addBooksBorrowed(book1);
        book1.setStatus(Book.Status.CHECKED_OUT);
        book1.setDueDate(LocalDate.now());

        Borrower b2 = system.getInit().getBorrower(1);
        book1.holdQueue.add(b2);

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("Great Gatsby\n \n 3\n \n");

        assertTrue(system.returnBooks(input, new PrintWriter(output)));
        assertTrue(output.toString().contains("Return confirmed!"));

        Scanner input1 = new Scanner("3\n \n");
        system.chooseOperations(input1, new PrintWriter(output));
        String out = output.toString();
        assertTrue(out.contains("Return confirmed!"));
        assertTrue(out.contains("Borrow book"));
        assertTrue(out.contains("Return book"));
        assertTrue(out.contains("Logout"));
    }

    @Test
    @DisplayName("Borrower selects logout and system confirms")
    void RESP_21_test_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
//        system.getCurrentBorrower();

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("3\n \n");

        system.logout(input, new PrintWriter(output));
        String out = output.toString();
        assertTrue(out.contains("Press Enter to confirm logout."));
    }

    @Test
    @DisplayName("System clears the session of the current borrower")
    void RESP_22_test_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");
//        system.getCurrentBorrower();

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("3\n \n");

        system.logout(input, new PrintWriter(output));
        String out = output.toString();
        assertTrue(out.contains("Press Enter to confirm logout."));
        assertNull(system.getCurrentBorrower());
    }

    @Test
    @DisplayName("System returns to user authentication")
    void RESP_23_test_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        system.authenticate("ashahlee", "password123");

        StringWriter output = new StringWriter();
        Scanner input = new Scanner("3\n \n");

        boolean logout = system.logout(input, new PrintWriter(output));
        assertNull(system.getCurrentBorrower());
        assertTrue(logout);
        assertTrue(output.toString().contains("Logged out."));

        StringWriter output2 = new StringWriter();
        system.welcome(new Scanner("ashahlee\npassword123"), new PrintWriter(output2));
        assertTrue(output2.toString().contains("Welcome to the Library System!\nEnter username:"));

    }
}
