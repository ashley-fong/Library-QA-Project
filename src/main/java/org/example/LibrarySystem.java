package org.example;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;

public class LibrarySystem {
    private Initializations init = new Initializations();
    Borrower currentBorrower;

    public Initializations getInit() {
        return init;
    }

    public Borrower getCurrentBorrower(){
        return currentBorrower;
    }

    public boolean welcome(Scanner input, PrintWriter output){
        boolean login = false;
        output.println("Welcome to the Library System!");
        output.flush();

        while (!login) {
            output.print("Enter username: ");
            output.flush();
            if (!input.hasNextLine()) return false;
            String username = input.nextLine();
            output.print("Enter password: ");
            output.flush();
            if (!input.hasNextLine()) return false;
            String password = input.nextLine();

            login = authenticate(username, password);

            if (!login) {
                output.println("Authentication failed. Please try again.");
                output.flush();
            }
        }
        return login;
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

    public int chooseOperations(Scanner input, PrintWriter output) {
            output.println("\nMENU: ");
            output.println("1. Borrow book");
            output.println("2. Return book");
            output.println("3. Logout");
            output.println("Select an option: ");
            output.flush();

            String choice = input.nextLine();
            switch (choice) {
                case "1":
                    return 1;

                case "2":
                    return 2;

                case "3":
                    return 3;

                default:
                    output.println("Invalid option. Try again.");
                    return -1;
            }
    }

    public void displayCatalogue(Borrower borrower, PrintWriter output) {
        output.println("Library Catalogue:");

        for (int i = 0; i < init.getCatalogue().getCatalogueSize(); i++){
            Book b = init.getCatalogue().getBook(i);
            String status;
            if(b.getReserved() == borrower){
                status = Book.Status.AVAILABLE.toString();
            } else {
                status = b.getStatus().toString();
            }

            output.println("Title: " + b.getTitle());
            output.println("Author: " + b.getAuthor());
            output.println("Status: " + status);
            output.println("Due Date: " + b.getDueDate());
            output.println("\n");
        }
    }

    public void borrowBooks(Scanner input, PrintWriter output) {
        boolean loop = true;

        while(loop) {
            displayCatalogue(currentBorrower, output);

            output.println(currentBorrower.getBorrowCount() + " book(s) currently borrowed.");
            output.println("Enter an available title to borrow: ");
            output.flush();

            String title = input.nextLine();

            Book currBook = null;
            for (int i = 0; i < init.getCatalogue().getCatalogueSize(); i++) {
                if (init.getCatalogue().getBook(i).getTitle().equals(title)) {
                    currBook = init.catalogue.getBook(i);
                    break;
                }
            }

            if (currBook == null) {
                output.println("Book with this title is not in library.");
                output.flush();
                continue;
            }

            boolean success = true;

            if (currentBorrower.hasHold(currBook)){
                output.println("You already have a hold on this book");
                output.flush();
//                borrowBooks(input, output);
                success = false;
            } else if (currentBorrower.hasBorrowed(currBook)){
                output.println("You already have this book checked out");
                output.flush();
//                borrowBooks(input, output);
                success = false;
            } else if (currBook.getStatus() != Book.Status.AVAILABLE || currBook.getReserved() != null) {
                output.println("This book is unavailable - you can place a hold");
                output.flush();
                success = false;
                holdBooks(currBook, input, output);

            }

            if(!success) {
                continue;
            } else {
                success = borrowBook(title);
                if (success) {
                    Book borrowedBook = init.getCatalogue().findByTitle(title);
                    output.println("Borrowing confirmed! " + title + " is due: " + borrowedBook.getDueDate() + ".");
                    output.println("You now have " + currentBorrower.getBorrowCount() + " book(s) currently borrowed.");
                    output.println("Press Enter to acknowledge completion.");
                    output.flush();
                    input.nextLine();
                    break;
                } else {
                    output.println("Unable to borrow \"" + title + "\". It may be unavailable or already borrowed.");
                    output.flush();
                }
            }
        }
    }

    public boolean borrowBook(String title){
        Book currBook = null;

        for (int i = 0; i < init.getCatalogue().getCatalogueSize(); i++) {
            if (init.getCatalogue().getBook(i).getTitle().equals(title)) {
                currBook = init.catalogue.getBook(i);
                break;
            }
        }

        if (currBook == null) {
            return false;
        }

        if ((currBook.getStatus() == Book.Status.AVAILABLE && currBook.getReserved() == null) || (currBook.getStatus() == Book.Status.ON_HOLD && currBook.getReserved() == currentBorrower)) {

            if (currentBorrower.getBorrowCount() >= 3) {
//                holdBooks(currBook, input, output);
                return false;
            }

            currBook.setDueDate(LocalDate.now());
            currBook.setStatus(Book.Status.CHECKED_OUT);
            currentBorrower.addBooksBorrowed(currBook);
            currBook.setReserved(null);
            currentBorrower.setMessage(null);
            return true;
        }
        return false;
    }

    public boolean returnBooks(Scanner input, PrintWriter output) {
        if (currentBorrower.getBorrowCount() <= 0) {
            output.println("You have no books currently borrowed.");
            output.flush();
            return false;
        }

        output.println("Currently Borrowed Books: ");
        for (Book b : currentBorrower.getBooksBorrowed()){
            output.println(b.getTitle() + " by " + b.getAuthor() + ". Due Date: " + b.getDueDate());
            output.flush();
        }

        output.println("Enter an available title to return: ");
        output.flush();

        String title = input.nextLine();

        boolean success = returnBook(title);

        if (!success) {
            if (currentBorrower.getBorrowCount() <= 0) {
                output.println("You have no books currently borrowed.");
                output.flush();
                return false;
            }
            output.println("Book with this title is not currently borrowed.");
            output.flush();
            return false;
        }

        output.println("Return confirmed!");
        output.println("Press Enter to acknowledge completion.");
        output.flush();
        input.nextLine();
        return true;
    }

    public boolean returnBook(String title) {
        if (currentBorrower == null) {
            return false;
        }

        if (currentBorrower.getBorrowCount() <= 0) {
            return false;
        }

        Book currBook = null;
        for (Book b : currentBorrower.getBooksBorrowed()) {
            if (b.getTitle().equals(title)) {
                currBook = b;
                break;
            }
        }

        if (currBook == null) {
            return false;
        }

        reserveBooks(currBook);
        currentBorrower.getBooksBorrowed().remove(currBook);
        currBook.setDueDate(null);
        return true;
    }


    public void reserveBooks(Book book){
        if(book.holdQueue.isEmpty()){
            book.setStatus(Book.Status.AVAILABLE);
            return;
        }

        book.setStatus(Book.Status.ON_HOLD);
        Borrower reserved = book.holdQueue.poll();
        book.setReserved(reserved);
        reserved.setMessage(book.getTitle() + " by " + book.getAuthor() + " is available for you to borrow.");
    }

    public void holdBooks(Book book, Scanner input, PrintWriter output) {
        output.println("Press Enter to confirm you would like to hold " + book.getTitle() + ".");
        output.flush();
        input.nextLine();
        holdBook(book);
        output.println("Hold confirmed! You are in the queue for " + book.getTitle() + ".");
        output.println("Press Enter to acknowledge completion.");
        output.flush();
        input.nextLine();
        borrowBooks(input, output);
    }

    public boolean holdBook(Book book) {
        currentBorrower.addBookHold(book);
        book.holdQueue.add(currentBorrower);
        book.setStatus(Book.Status.ON_HOLD);
        return true;
    }

    public boolean logout(Scanner input, PrintWriter output){
        output.println("Press Enter to confirm logout.");
        output.flush();
        input.nextLine();
        logout();
        output.println("Logged out.");
        output.flush();
        return true;
    }

    public void logout(){
        currentBorrower = null;
    }


}
