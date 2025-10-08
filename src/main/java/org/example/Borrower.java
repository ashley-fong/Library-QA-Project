package org.example;

import java.util.ArrayList;

public class Borrower {
    String username;
    String password;
    int borrowCount;
    ArrayList<Book> bookHolds;

    Borrower(String username, String password){
        this.username = username;
        this.password = password;
        this.borrowCount = 0;
        bookHolds = new ArrayList<>();
    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public void addBookHold(Book book){
        bookHolds.add(book);
    }

    public ArrayList<Book> getBookHolds() {
        return bookHolds;
    }

}
