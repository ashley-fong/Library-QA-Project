package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LibraryATest {

    @Test
    @DisplayName("Multi-User Borrow and Return with Availability Validated")
    void A_TEST_01() {
        LibrarySystem system = new LibrarySystem();
        system.init.initializeLibrary();
        system.init.initializeAccounts();

        Scanner input1 = new Scanner("ashahlee\npassword123\n1\nGreat Gatsby\n\n\n3\n\n");
        StringWriter output1 = new StringWriter();
        system.welcome(input1, new PrintWriter(output1, true));
        assertTrue(output1.toString().contains("Welcome"));
        assertTrue(output1.toString().contains("MENU:"));
        assertTrue(output1.toString().contains("Library Catalogue:"));
        assertTrue(output1.toString().contains("You have selected: Great Gatsby"));
        assertTrue(output1.toString().contains("This book is available."));
        assertTrue(output1.toString().contains("You are eligible to borrow"));
        assertTrue(output1.toString().contains("Borrowing confirmed!"));
        assertTrue(output1.toString().contains("Logged out."));
        output1.flush();

        Scanner input2 = new Scanner("lukescott3\nravenshoops\n1\n\n3\n\n");
        StringWriter output2 = new StringWriter();
        system.welcome(input2, new PrintWriter(output2, true));
        assertTrue(output2.toString().contains("Welcome"));
        assertTrue(output2.toString().contains("MENU:"));
        assertTrue(output2.toString().contains("Library Catalogue:"));
        assertTrue(output2.toString().contains("Title: Great Gatsby\nAuthor: F. Scott FitzGerald\nStatus: CHECKED_OUT"));
        assertTrue(output2.toString().contains("Logged out."));
        output2.flush();

        Scanner input3 = new Scanner("ashahlee\npassword123\n2\nGreat Gatsby\n\n3\n\n");
        StringWriter output3 = new StringWriter();
        system.welcome(input3, new PrintWriter(output3, true));
        assertTrue(output3.toString().contains("Welcome"));
        assertTrue(output3.toString().contains("MENU:"));
        assertTrue(output3.toString().contains("Currently Borrowed Books:"));
        assertTrue(output3.toString().contains("You have selected: Great Gatsby"));
        assertTrue(output3.toString().contains("Return confirmed!"));
        assertTrue(output3.toString().contains("Logged out."));
        output3.flush();

        Scanner input4 = new Scanner("lukescott3\nravenshoops\n1\n\n3\n\n");
        StringWriter output4 = new StringWriter();
        system.welcome(input4, new PrintWriter(output4, true));
        assertTrue(output4.toString().contains("Welcome"));
        assertTrue(output4.toString().contains("MENU:"));
        assertTrue(output4.toString().contains("Library Catalogue:"));
        assertTrue(output4.toString().contains("Title: Great Gatsby\nAuthor: F. Scott FitzGerald\nStatus: AVAILABLE"));
        assertTrue(output4.toString().contains("Logged out."));
        output4.flush();

    }

    @Test
    @DisplayName("Initialization and Authentication with Error Handling")
    void A_TEST_02() {
        LibrarySystem system = new LibrarySystem();
        system.init.initializeLibrary();
        system.init.initializeAccounts();
        assertEquals(20, system.init.getCatalogue().getCatalogueSize());
        assertEquals(3, system.init.getAccountSize());

        Scanner input1 = new Scanner("ashahlee\npassword123\n3\n\n");
        StringWriter output1 = new StringWriter();
        system.welcome(input1, new PrintWriter(output1, true));
        assertTrue(output1.toString().contains("Welcome"));
        assertTrue(output1.toString().contains("MENU:"));
        assertTrue(output1.toString().contains("Borrow book"));
        assertTrue(output1.toString().contains("Return book"));
        assertTrue(output1.toString().contains("Logout"));
        assertTrue(output1.toString().contains("Logged out."));
        output1.flush();

        Scanner input2 = new Scanner("rgilmor\nstarhollow\n");
        StringWriter output2 = new StringWriter();
        system.welcome(input2, new PrintWriter(output2, true));
        assertTrue(output2.toString().contains("Welcome"));
        assertTrue(output2.toString().contains("Authentication failed. Please try again.\nEnter username:"));
        output2.flush();
    }
}
