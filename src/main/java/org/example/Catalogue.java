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

    Book getBook(int index){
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

    public void displayCatalogue(Borrower borrower) {
        System.out.println("Library Catalogue:");
        String status = "";

        for (Book b : catalogue) {
//            if (b.getAvailable()) {
//                status = "Available";
//            } else if (b.getDueDate() != null) {
//                status = "Checked Out";
//                for (Book holds : borrower.getBookHolds()) {
//                    if (b.getTitle().equals(holds.getTitle())) {
//                        status = "On Hold";
//                        break;
//                    }
//                }
//            }

            System.out.println("Title: " + b.getTitle());
            System.out.println("Author: " + b.getAuthor());
            System.out.println("Status: " + b.getStatus());
            System.out.println("Due Date: " + b.getDueDate());
            System.out.println("\n");
        }

    }

}
