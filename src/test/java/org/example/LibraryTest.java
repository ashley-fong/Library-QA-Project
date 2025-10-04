package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryTest {

    @Test
    @DisplayName("Check library catalogue size is 20")
    void RESP_01_test_01(){
        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        int size = catalogue.getCatalogueSize();

        assertEquals(20, size);
    }

    @Test
    @DisplayName("Check library catalogue for valid book - Great Gatsby.")
    void RESP_01_test_02(){

        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        Book book = catalogue.getBook(0);
        String title = book.getTitle();
        assertEquals("Great Gatsby",title);
    }

    @Test
    @DisplayName("Check borrower accounts size is 3")
    void RESP_02_test_01(){
        InitializeAccounts accounts = new InitializeAccounts();

        int size = accounts.getAccountSize();

        assertEquals(3, size);
    }

    @Test
    @DisplayName("Check borrower accounts for valid username - ashahlee")
    void RESP_02_test_02() {
        InitializeAccounts accounts = new InitializeAccounts();
        Borrower borrower = accounts.getBorrower(0);

        String un = borrower.getUsername();
        assertEquals("ashahlee", un);
    }

    @Test
    @DisplayName("Check borrower accounts for valid password - password123")
    void RESP_02_test_03() {
        InitializeAccounts accounts = new InitializeAccounts();
        Borrower borrower = accounts.getBorrower(0);

        String pw = borrower.getPassword();
        assertEquals("password123", pw);
    }
}
