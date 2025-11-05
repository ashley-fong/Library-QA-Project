package org.example;

import java.io.PrintWriter;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Library {
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        PrintWriter output = new PrintWriter(System.out);

        LibrarySystem system = new LibrarySystem();
        system.getInit().initializeLibrary();
        system.getInit().initializeAccounts();

        boolean running = true;
        while (running) {
            boolean authenticated = system.welcome(input, output);

            while (authenticated) {
                if (system.getCurrentBorrower() != null) {
                    if (system.getCurrentBorrower().getMessage() != null) {
                        output.println(system.getCurrentBorrower().getMessage());
                        output.flush();
                    }

                    int choice = system.chooseOperations(input, output);

                    switch (choice) {
                        case 1:
                            system.borrowBooks(input, output);
                            break;

                        case 2:
                            system.returnBooks(input, output);
                            break;

                        case 3:
                            authenticated = false;
                            system.logout(input, output);
                            break;
                    }
                }
            }
        }
    }
}