package org.example;

import java.util.ArrayList;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Library {
    public static void main(String[] args) {
        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.init.initializeLibrary();
        ArrayList<Borrower> accounts = system.init.initializeAccounts();

        // HARDCODED
        system.authenticate("ashahlee", "password123");

        if (system.getCurrentBorrower() != null) {
            ArrayList<String> operations = system.getAvailableOperations();
            for (int i = 0; i < operations.size(); i++) {
                System.out.println(operations.get(i));
            }

        } else {
            System.out.println("Authentication failed.");
        }

    }

}