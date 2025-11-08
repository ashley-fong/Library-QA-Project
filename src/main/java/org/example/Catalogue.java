package org.example;

import java.util.ArrayList;

public class Catalogue {
    ArrayList<Book> catalogue;

    public Catalogue(){
        catalogue = new ArrayList<Book>();
    }

    public void addBook(Book book){
        catalogue.add(book);
    }

    public int getCatalogueSize(){
        return catalogue.size();
    }

    public Book findByTitle(String title) {
        for (Book b : catalogue) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                return b;
            }
        }
        return null;
    }

    public Book getBook(int index){
        return catalogue.get(index);
    }

    public ArrayList<Book> getAvailableBooks(Borrower borrower) {
        ArrayList<Book> available = new ArrayList<>();

        for(Book b : borrower.getBookHolds()){
            if(b.getStatus() == Book.Status.AVAILABLE){
                available.add(b);
            }
        }

        if(available.isEmpty()){
            return null;
        }
        return available;
    }

}
