package org.example;

import java.util.ArrayList;

public class LibrarySystem {
    Initializations init = new Initializations();
    Borrower currentBorrower;

    public boolean authenticate(String username, String password) {
        for (Borrower borrower : init.getAccounts()) {
            if (borrower.getUsername().equals(username) && borrower.getPassword().equals(password)) {
                currentBorrower = borrower;
                return true;
            }
        }
        return false;
    }

    public Borrower getCurrentBorrower(){
        return currentBorrower;
    }

    public Book.Status borrow(Book book){
        return book.getStatus();
    }

    public void logout(){
        currentBorrower = null;
    }

    public ArrayList<String> getAvailableOperations() {
        ArrayList<String> operations = new ArrayList<>();
        if (currentBorrower != null) {
            operations.add("Borrow books");
            operations.add("Return books");
            operations.add("Hold books");
            operations.add("Logout");
        }
        return operations;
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
