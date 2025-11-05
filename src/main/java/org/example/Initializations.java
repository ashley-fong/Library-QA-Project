package org.example;

import java.util.ArrayList;

public class Initializations {

    Catalogue catalogue = new Catalogue();
    ArrayList<Borrower> accounts = new ArrayList<>();

    public Catalogue initializeLibrary(){
        catalogue.addBook(new Book("The Great Gatsby", "F. Scott FitzGerald"));
        catalogue.addBook(new Book("To Kill a Mockingbird", "Harper Lee"));
        catalogue.addBook(new Book("1984", "George Orwell"));
        catalogue.addBook(new Book("Pride and Prejudice", "Jane Austen"));
        catalogue.addBook(new Book("The Hobbit", "J.R.R. Tolkien"));
        catalogue.addBook(new Book("Harry Potter", "J.K. Rowling"));
        catalogue.addBook(new Book("The Catcher in the Rye", "J.D. Salinger"));
        catalogue.addBook(new Book("Animal Farm", "George Orwell"));
        catalogue.addBook(new Book("Lord of the Flies", "William Golding"));
        catalogue.addBook(new Book("Jane Eyre", "Charlotte Bronte"));
        catalogue.addBook(new Book("Wuthering Heights", "Emily Bronte"));
        catalogue.addBook(new Book("Moby Dick", "Herman Melville"));
        catalogue.addBook(new Book("The Odyssey", "Homer"));
        catalogue.addBook(new Book("Hamlet", "William Shakespeare"));
        catalogue.addBook(new Book("War and Peace", "Leo Tolstoy"));
        catalogue.addBook(new Book("The Divine Comedy", "Dante Alighieri"));
        catalogue.addBook(new Book("Crime and Punishment", "Fyodor Dostoevsky"));
        catalogue.addBook(new Book("Don Quixote", "Miguel de Cervantes"));
        catalogue.addBook(new Book("The Iliad", "Homer"));
        catalogue.addBook(new Book("Ulysses", "James Joyce"));
        return catalogue;
    }

    public ArrayList<Borrower> initializeAccounts(){
        accounts.add(new Borrower("alice", "pass123"));
        accounts.add(new Borrower("bob", "pass456"));
        accounts.add(new Borrower("charlie", "pass789"));
        return accounts;
    }

    public ArrayList<Borrower> getAccounts(){
        return accounts;
    }

    public Borrower getBorrower(int index){
        return accounts.get(index);
    }

    public int getAccountSize(){
        return accounts.size();
    }

    public Catalogue getCatalogue(){
        return catalogue;
    }

    public Borrower findByUsername(String username) {
        if (username == null) return null;

        for (Borrower b : getAccounts()) {
            if (b.getUsername().equalsIgnoreCase(username)) {
                return b;
            }
        }
        return null;
    }

}
