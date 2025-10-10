package org.example;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Library {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        PrintWriter output = new PrintWriter(System.out);

        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.init.initializeLibrary();
        ArrayList<Borrower> accounts = system.init.initializeAccounts();

        output.println("Welcome to the Library System!");

        output.print("Enter username: ");
        output.flush();
        String username = input.nextLine();
        output.print("Enter password: ");
        output.flush();
        String password = input.nextLine();

//        system.authenticate(username, password);

        // HARDCODED
        system.authenticate("ashahlee", "password123");

        if (system.getCurrentBorrower() != null) {
            system.chooseOperations(input, output);

        } else {
            output.println("Authentication failed.");
        }

    }

}