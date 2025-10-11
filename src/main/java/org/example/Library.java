package org.example;

import java.util.ArrayList;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Library {
    public static void main(String[] args) {

        LibrarySystem system = new LibrarySystem();
        Catalogue catalogue = system.init.initializeLibrary();
        ArrayList<Borrower> accounts = system.init.initializeAccounts();

        system.welcome();

    }

}