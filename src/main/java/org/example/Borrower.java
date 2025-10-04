package org.example;

public class Borrower {
    String username;
    String password;
    int borrowCount;

    Borrower(String username, String password){
        this.username = username;
        this.password = password;
        this.borrowCount = 0;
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
}
