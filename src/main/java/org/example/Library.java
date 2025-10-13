package org.example;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Library {
    public static void main(String[] args) {

        LibrarySystem system = new LibrarySystem();
        system.init.initializeLibrary();
        system.init.initializeAccounts();
        system.welcome(new Scanner(System.in), new PrintWriter(System.out));

    }

}