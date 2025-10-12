package org.example;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Queue;

public class Book {
    public enum Status {
        AVAILABLE,
        CHECKED_OUT,
        ON_HOLD
    }

    String title;
    String author;
    Status status;
    LocalDate dueDate;
    Queue<Borrower> holdQueue = new LinkedList<>();
    Borrower reserved;

    Book(String title, String author){
        this.title = title;
        this.author = author;
        this.status = Status.AVAILABLE;
    }

    public String getTitle(){
        return title;
    }

    public String getAuthor(){
        return author;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status){
        this.status = status;
    }

    public LocalDate getDueDate(){
        return dueDate;
    }

    public void setDueDate(LocalDate date) {
        if (date == null) {
            this.dueDate = null;
        } else {
            this.dueDate = date.plusDays(14);
        }
    }

    public boolean inHoldQueue(Borrower borrower) {
        return holdQueue.contains(borrower);
    }

    public Borrower getReserved() {
        return reserved;
    }

    public void setReserved(Borrower b){
        this.reserved = b;
    }
}
