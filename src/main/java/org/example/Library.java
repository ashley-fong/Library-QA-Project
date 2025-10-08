package org.example;

import java.util.ArrayList;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Library {
    public static void main(String[] args) {
        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        InitializeAccounts accounts = new InitializeAccounts();

        // HARDCODED
        accounts.authenticate("ashahlee", "password123");

        if (accounts.getCurrentBorrower() != null) {
            ArrayList<String> operations = accounts.getAvailableOperations();
            for (int i = 0; i < operations.size(); i++) {
                System.out.println(operations.get(i));
            }


        } else {
            System.out.println("Authentication failed.");
        }

    }

}