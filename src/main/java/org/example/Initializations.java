package org.example;

import java.util.ArrayList;

public class Initializations {

    Catalogue catalogue = new Catalogue();
    ArrayList<Borrower> accounts = new ArrayList<>();

    public Catalogue initializeLibrary(){
        catalogue.addBook(new Book("Great Gatsby", "F. Scott FitzGerald"));
        catalogue.addBook(new Book("Hunger Games", "Suzanne Collins"));
        catalogue.addBook(new Book("The Maze Runner", "James Dashner"));
        catalogue.addBook(new Book("Divergent", "Veronica Roth"));
        catalogue.addBook(new Book("The Fault in Our Stars", "John Green"));
        catalogue.addBook(new Book("People We Meet On Vacation", "Emily Henry"));
        catalogue.addBook(new Book("The Perks of Being A Wallflower", "Stephen Chbosky"));
        catalogue.addBook(new Book("The Lightning Thief", "Rick Riordan"));
        catalogue.addBook(new Book("The Summer I Turned Pretty", "Jenny Han"));
        catalogue.addBook(new Book("Little Women", "Louisa May Alcott"));
        catalogue.addBook(new Book("Harry Potter and the Sorcerer's Stone", "J.K. Rowling"));
        catalogue.addBook(new Book("Twilight", "Stephenie Meyer"));
        catalogue.addBook(new Book("The Young Elites", "Marie Lu"));
        catalogue.addBook(new Book("The Notebook", "Nicholas Sparks"));
        catalogue.addBook(new Book("City of Bones", "Cassandra Clare"));
        catalogue.addBook(new Book("Daisy Jones and the Six", "Taylor Jenkins Reid"));
        catalogue.addBook(new Book("A Court of Thorns and Roses", "Sarah J. Mass"));
        catalogue.addBook(new Book("Pride and Prejudice", "Jane Austen"));
        catalogue.addBook(new Book("The Hobbit", "J.R.R. Tolkien"));
        catalogue.addBook(new Book("Life of Pi", "Yann Martel"));
        return catalogue;
    }

    public ArrayList<Borrower> initializeAccounts(){
        accounts.add(new Borrower("ashahlee", "password123"));
        accounts.add(new Borrower("lukescott3", "ravenshoops"));
        accounts.add(new Borrower("rgilmore", "starshollow"));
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

}
