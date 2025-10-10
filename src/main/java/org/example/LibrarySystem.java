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

    public boolean borrowBooks(Scanner input) {

//        Scanner input = new Scanner(System.in);
//        PrintWriter output = new PrintWriter(System.out);
        output.println("Enter an available title to borrow: ");
        output.flush();

        String title = input.nextLine();

        if (title == null) {
            System.out.println("Please enter a title.");
            return false;
        }

        for (int i = 0; i < init.getCatalogue().getCatalogueSize(); i++) {
            Book currBook = init.catalogue.getBook(i);

            if (currBook.getTitle().equals(title)) {
                System.out.println("You have selected: " + currBook.getTitle() + " by " + currBook.getAuthor());

                if (currBook.getStatus() == Book.Status.AVAILABLE) {
                    currBook.setDueDate(LocalDate.now());
                    currBook.setStatus(Book.Status.CHECKED_OUT);
                    System.out.println("This book is available - borrowing confirmed! Due: " + currBook.getDueDate());
                    return true;
                } else {
                    System.out.println("Sorry, this book is not available.");
                    return false;
                }
            }
        }
        System.out.println("Book with this title is not in library.");
        return false;
    }

    public void logout(){
        currentBorrower = null;
    }

    public void getOperations(PrintWriter output) {
        output.println("\nAvailable operations:");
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
                borrowBooks(input);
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
}
