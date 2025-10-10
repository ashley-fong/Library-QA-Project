package org.example;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;

public class LibrarySystem {
    Initializations init = new Initializations();
    Scanner input = new Scanner(System.in);
    PrintWriter output = new PrintWriter(System.out);
    Borrower currentBorrower;

    public Borrower getCurrentBorrower(){
        return currentBorrower;
    }

    public boolean authenticate(String username, String password) {
        for (Borrower borrower : init.getAccounts()) {
            if (borrower.getUsername().equals(username) && borrower.getPassword().equals(password)) {
                currentBorrower = borrower;
                return true;
            }
        }
        return false;
    }

    public void getOperations(PrintWriter output) {
        output.println("\nMENU: ");
        output.println("1. Borrow book");
        output.println("2. Return book");
        output.println("3. Hold book");
        output.println("4. Logout");
        output.print("Select an option: ");
        output.flush();
    }

    public void chooseOperations(Scanner input, PrintWriter output) {

        int choice = -1;
        while (choice != 4) {
            getOperations(output);

            if (input.hasNextInt()) {
                choice = input.nextInt();
                input.nextLine();
                handleOperations(choice);
            } else {
                output.println("Invalid input. Enter a number.");
                output.flush();
                input.nextLine();
            }
        }
    }

    public void handleOperations(int choice) {
        switch (choice) {
            case 1:
                displayCatalogue(currentBorrower);
                borrowBooks(input, output);
                break;

            case 2:
                System.out.println("Return book");
                break;

            case 3:
                System.out.println("Hold book");
                break;

            case 4:
                System.out.println("Logging out.");
                logout();
                break;

            default:
                System.out.println("Invalid option. Try again.");
                break;
        }
    }

    public void displayCatalogue(Borrower borrower) {
        System.out.println("Library Catalogue:");

        for (int i = 0; i < init.getCatalogue().getCatalogueSize(); i++){
            Book b = init.getCatalogue().getBook(i);

            System.out.println("Title: " + b.getTitle());
            System.out.println("Author: " + b.getAuthor());
            System.out.println("Status: " + b.getStatus());
            System.out.println("Due Date: " + b.getDueDate());
            System.out.println("\n");
        }
    }

    public boolean borrowBooks(Scanner input, PrintWriter output) {

        output.println("Enter an available title to borrow: ");
        output.flush();

        String title = input.nextLine();

        if (title == null) {
            System.out.println("Please enter a title.");
            return false;
        }
        Book currBook = null;

        for (int i = 0; i < init.getCatalogue().getCatalogueSize(); i++) {
            currBook = init.catalogue.getBook(i);

            if (currBook.getTitle().equals(title)) {
                break;
            }
        }

        if (currBook == null) {
            System.out.println("Book with this title is not in library.");
            return false;
        }

        System.out.println("You have selected: " + currBook.getTitle() + " by " + currBook.getAuthor());

        if (currBook.getStatus() == Book.Status.AVAILABLE) {
            if (currentBorrower.getBorrowCount() >= 3) {
                output.println("You are at the borrowing limit - you can place a hold");
                // hold func
                return false;
            }
            currBook.setDueDate(LocalDate.now());
            currBook.setStatus(Book.Status.CHECKED_OUT);
            System.out.println("This book is available - borrowing confirmed! Due: " + currBook.getDueDate());
            return true;

        } else {
            if (currentBorrower.hasHold(currBook)){
                output.println("You already have a hold on this book");
                return false;
            } else if (currentBorrower.hasBorrowed(currBook)){
                output.println("You already have this book checked out");
                return false;
            }
            output.println("unavail - hold");
            //hold func
            return false;
        }
    }

    public void logout(){
        currentBorrower = null;
    }


}
