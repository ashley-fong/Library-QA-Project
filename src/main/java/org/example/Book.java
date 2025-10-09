package org.example;

import java.time.LocalDate;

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

    public void setDueDate(LocalDate date){
        this.dueDate = date;
    }

}
