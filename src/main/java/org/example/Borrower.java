package org.example;

import java.util.ArrayList;

public class Borrower {
    String username;
    String password;
    ArrayList<Book> bookHolds;
    ArrayList<Book> booksBorrowed;
    String message;

    Borrower(String username, String password){
        this.username = username;
        this.password = password;
        bookHolds = new ArrayList<>();
        booksBorrowed = new ArrayList<>();
        message = null;
    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public int getBorrowCount() {
        return booksBorrowed.size();
    }

    public ArrayList<Book> getBooksBorrowed() {
        return booksBorrowed;
    }

    public void addBooksBorrowed(Book book){
        booksBorrowed.add(book);
    }

    public boolean hasBorrowed(Book book) { return booksBorrowed.contains(book); }

    public void addBookHold(Book book){
        bookHolds.add(book);
    }

    public ArrayList<Book> getBookHolds() {
        return bookHolds;
    }

    public boolean hasHold(Book book) { return bookHolds.contains(book); }

    public String getMessage(){
        return message;
    }

    public void setMessage(String msg){
        this.message = msg;
    }


}
