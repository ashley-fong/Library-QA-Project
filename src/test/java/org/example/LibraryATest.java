package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class LibraryATest {

    @Test
    @DisplayName("Multi-User Borrow and Return with Availability Validated")
    void A_TEST_01() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        // User Session 1
        Scanner u1input1 = new Scanner("ashahlee\npassword123\n");
        StringWriter u1output1 = new StringWriter();
        system.welcome(u1input1, new PrintWriter(u1output1, true));
        assertNotNull(system.getCurrentBorrower());

        Scanner u1input2 = new Scanner("1\n");
        StringWriter u1output2 = new StringWriter();
        system.chooseOperations(u1input2, new PrintWriter(u1output2));
        assertTrue(u1output2.toString().contains("MENU: \n1. Borrow book"));

        Scanner u1input3 = new Scanner("Great Gatsby\n\n\n");
        StringWriter u1output3 = new StringWriter();
        system.borrowBooks(u1input3, new PrintWriter(u1output3));
        assertTrue(u1output3.toString().contains("Library Catalogue:"));
        assertTrue(u1output3.toString().contains("You have selected: Great Gatsby"));
        assertTrue(u1output3.toString().contains("This book is available."));
        assertTrue(u1output3.toString().contains("Enter to confirm you would like to borrow"));
        assertTrue(u1output3.toString().contains("Borrowing confirmed!"));

        Scanner u1input4 = new Scanner("3\n\n");
        StringWriter u1output4 = new StringWriter();
        system.logout(u1input4, new PrintWriter(u1output4));
        assertTrue(u1output4.toString().contains("Logged out."));
        assertNull(system.getCurrentBorrower());

        // User Session 2
        Scanner u2input1 = new Scanner("lukescott3\nravenshoops\n");
        StringWriter u2output1 = new StringWriter();
        system.welcome(u2input1, new PrintWriter(u2output1, true));
        assertNotNull(system.getCurrentBorrower());

        Scanner u2input2 = new Scanner("1\n");
        StringWriter u2output2 = new StringWriter();
        system.chooseOperations(u2input2, new PrintWriter(u2output2));
        assertTrue(u2output2.toString().contains("MENU: \n1. Borrow book"));

        Scanner u2input3 = new Scanner("\n");
        StringWriter u2output3 = new StringWriter();
        system.borrowBooks(u2input3, new PrintWriter(u2output3));
        assertTrue(u2output3.toString().contains("Library Catalogue:"));
        assertTrue(u2output3.toString().contains("Title: Great Gatsby\nAuthor: F. Scott FitzGerald\nStatus: CHECKED_OUT"));

        Scanner u2input4 = new Scanner("3\n\n");
        StringWriter u2output4 = new StringWriter();
        system.logout(u2input4, new PrintWriter(u2output4));
        assertTrue(u2output4.toString().contains("Logged out."));
        assertNull(system.getCurrentBorrower());

        // User Session 3
        Scanner u3input1 = new Scanner("ashahlee\npassword123\n");
        StringWriter u3output1 = new StringWriter();
        system.welcome(u3input1, new PrintWriter(u3output1, true));
        assertNotNull(system.getCurrentBorrower());

        Scanner u3input2 = new Scanner("2\n");
        StringWriter u3output2 = new StringWriter();
        system.chooseOperations(u3input2, new PrintWriter(u3output2));
        assertTrue(u3output2.toString().contains("MENU: \n1. Borrow book\n2. Return book"));

        Scanner u3input3 = new Scanner("Great Gatsby\n\n");
        StringWriter u3output3 = new StringWriter();
        system.returnBooks(u3input3, new PrintWriter(u3output3));
        assertTrue(u3output3.toString().contains("Currently Borrowed Books:"));
        assertTrue(u3output3.toString().contains("You have selected: Great Gatsby"));
        assertTrue(u3output3.toString().contains("Return confirmed!"));

        Scanner u3input4 = new Scanner("3\n\n");
        StringWriter u3output4 = new StringWriter();
        system.logout(u3input4, new PrintWriter(u3output4));
        assertTrue(u3output4.toString().contains("Logged out."));
        assertNull(system.getCurrentBorrower());

        // User Session 4
        Scanner u4input1 = new Scanner("lukescott3\nravenshoops\n");
        StringWriter u4output1 = new StringWriter();
        system.welcome(u4input1, new PrintWriter(u4output1, true));
        assertNotNull(system.getCurrentBorrower());

        Scanner u4input2 = new Scanner("1\n");
        StringWriter u4output2 = new StringWriter();
        system.chooseOperations(u4input2, new PrintWriter(u4output2));
        assertTrue(u4output2.toString().contains("MENU: \n1. Borrow book"));

        Scanner u4input3 = new Scanner("\n");
        StringWriter u4output3 = new StringWriter();
        system.borrowBooks(u4input3, new PrintWriter(u4output3));
        assertTrue(u4output3.toString().contains("Library Catalogue:"));
        assertTrue(u4output3.toString().contains("Title: Great Gatsby\nAuthor: F. Scott FitzGerald\nStatus: AVAILABLE"));

        Scanner u4input4 = new Scanner("3\n\n");
        StringWriter u4output4 = new StringWriter();
        system.logout(u4input4, new PrintWriter(u4output4));
        assertTrue(u4output4.toString().contains("Logged out."));
        assertNull(system.getCurrentBorrower());
    }

    @Test
    @DisplayName("Initialization and Authentication with Error Handling")
    void A_TEST_02() {
        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();
        assertEquals(20, system.getInit().getCatalogue().getCatalogueSize());
        assertEquals(3, system.getInit().getAccountSize());

        Scanner u1input1 = new Scanner("ashahlee\npassword123\n");
        StringWriter u1output1 = new StringWriter();
        system.welcome(u1input1, new PrintWriter(u1output1, true));
        assertNotNull(system.getCurrentBorrower());

        Scanner u1input2 = new Scanner("\n");
        StringWriter u1output2 = new StringWriter();
        system.chooseOperations(u1input2, new PrintWriter(u1output2));
        assertTrue(u1output2.toString().contains("MENU: \n1. Borrow book\n2. Return book\n3. Logout"));

        Scanner u1input3 = new Scanner("3\n\n");
        StringWriter u1output3 = new StringWriter();
        system.logout(u1input3, new PrintWriter(u1output3));
        assertTrue(u1output3.toString().contains("Logged out."));
        assertNull(system.getCurrentBorrower());

        Scanner input2 = new Scanner("rgilmor\nstarhollow\n\n\n");
        StringWriter output2 = new StringWriter();
        boolean result = system.welcome(input2, new PrintWriter(output2, true));
        assertFalse(result);
        assertTrue(output2.toString().contains("Welcome to the Library System"));
        assertTrue(output2.toString().contains("Authentication failed. Please try again.\nEnter username:"));

    }
}
