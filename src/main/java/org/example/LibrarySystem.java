package org.example;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;

public class LibrarySystem {
    Initializations init = new Initializations();
    Borrower currentBorrower;

    public Borrower getCurrentBorrower(){
        return currentBorrower;
    }

    public void welcome(Scanner input, PrintWriter output){
        boolean running = true;
        while (running) {
            boolean login = false;
            output.println("Welcome to the Library System!");
            output.flush();

            while (!login) {
                output.print("Enter username: ");
                output.flush();
                if (!input.hasNextLine()) return;
                String username = input.nextLine();
                output.print("Enter password: ");
                output.flush();
                if (!input.hasNextLine()) return;
                String password = input.nextLine();

                login = authenticate(username, password);

                if (!login) {
                    output.println("Authentication failed. Please try again.");
                    output.flush();
                }
            }

            if (currentBorrower.getMessage() != null) {
                output.println(currentBorrower.getMessage());
                output.flush();

            }
            chooseOperations(input, output);
            running = false;
        }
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

//    public void getOperations(PrintWriter output) {
//        output.println("\nMENU: ");
//        output.println("1. Borrow book");
//        output.println("2. Return book");
//        output.println("3. Logout");
//        output.println("Select an option: ");
//        output.flush();
//    }

    public void chooseOperations(Scanner input, PrintWriter output) {
        boolean running = true;
        while (running) {
            output.println("\nMENU: ");
            output.println("1. Borrow book");
            output.println("2. Return book");
            output.println("3. Logout");
            output.println("Select an option: ");
            output.flush();

            String choice = input.nextLine();
            switch (choice) {
                case "1":
                    borrowBooks(input, output);
                    break;

                case "2":
                    returnBooks(input, output);
                    break;

                case "3":
                    output.println("Logging out.");
                    output.flush();
                    running = false;
                    logout(input, output);
                    break;

                default:
                    output.println("Invalid option. Try again.");
                    break;
            }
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

        displayCatalogue(currentBorrower, output);

        output.println("Enter an available title to borrow: ");
        output.flush();

        if (!input.hasNextLine()) {
            output.println("Please enter a title.");
            output.flush();
        }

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
            return;
        }

        output.println("You have selected: " + currBook.getTitle() + " by " + currBook.getAuthor());
        output.flush();

        if ((currBook.getStatus() == Book.Status.AVAILABLE && currBook.getReserved() == null) || (currBook.getStatus() == Book.Status.ON_HOLD && currBook.getReserved() == currentBorrower)) {
            output.println("This book is available.");
            if (currentBorrower.getBorrowCount() >= 3) {
                output.println("You are at the borrowing limit - you can place a hold");
                output.flush();
                holdBooks(currBook, input, output);
                return;

            }
            output.println("You are eligible to borrow (" + currentBorrower.getBorrowCount() + " book(s) currently borrowed).");
            output.println("Press Enter to confirm you would like to borrow " + title +".");
            output.flush();
            input.nextLine();
            currBook.setDueDate(LocalDate.now());
            currBook.setStatus(Book.Status.CHECKED_OUT);
            currentBorrower.addBooksBorrowed(currBook);
            currBook.setReserved(null);
            output.println("Borrowing confirmed! " + title + " is due: " + currBook.getDueDate() + ".");
            output.println("You now have " + currentBorrower.getBorrowCount() + " book(s) currently borrowed.");
            output.println("Press Enter to acknowledge completion.");
            output.flush();
            input.nextLine();

        } else {
            if (currentBorrower.hasHold(currBook)){
                output.println("You already have a hold on this book");
                output.flush();
                borrowBooks(input, output);

            } else if (currentBorrower.hasBorrowed(currBook)){
                output.println("You already have this book checked out");
                output.flush();
                borrowBooks(input, output);

            } else {
                output.println("This book is unavailable - you can place a hold");
                output.flush();
                holdBooks(currBook, input, output);
            }
        }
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

        Book currBook = null;

        for (int i = 0; i < currentBorrower.getBorrowCount(); i++) {
            if (currentBorrower.getBooksBorrowed().get(i).getTitle().equals(title)) {
                currBook = currentBorrower.getBooksBorrowed().get(i);
                break;
            }
        }

        if (currBook == null) {
            output.println("Book with this title is not currently borrowed.");
            output.flush();
            return true;
        }

        output.println("You have selected: " + currBook.getTitle() + " by " + currBook.getAuthor());
        output.flush();
        reserveBooks(currBook);
        currentBorrower.getBooksBorrowed().remove(currBook);
        currBook.setDueDate(null);
        output.println("Return confirmed!");
        output.println("Press Enter to acknowledge completion.");
        output.flush();
        input.nextLine();
        return true;
    }

    public boolean reserveBooks(Book book){
        if(book.holdQueue.isEmpty()){
            book.setStatus(Book.Status.AVAILABLE);
            return false;
        }

        book.setStatus(Book.Status.ON_HOLD);
        Borrower reserved = book.holdQueue.poll();
        book.setReserved(reserved);
        reserved.setMessage(book.getTitle() + " by " + book.getAuthor() + " is available for you to borrow.");
        return true;
    }

    public void holdBooks(Book book, Scanner input, PrintWriter output) {
        output.println("Press Enter to confirm you would like to hold " + book.getTitle() + ".");
        output.flush();
        input.nextLine();
        currentBorrower.addBookHold(book);
        book.holdQueue.add(currentBorrower);
        book.setStatus(Book.Status.ON_HOLD);
        output.println("Hold confirmed! You are in the queue for " + book.getTitle() + ".");
        output.println("Press Enter to acknowledge completion.");
        output.flush();
        input.nextLine();
//                borrowBooks(input, output);
    }

    public boolean logout(Scanner input, PrintWriter output){
        output.println("Press Enter to confirm logout.");
        output.flush();
        input.nextLine();
        currentBorrower = null;
        output.println("Logged out.");
        output.flush();
        return true;
    }


}
