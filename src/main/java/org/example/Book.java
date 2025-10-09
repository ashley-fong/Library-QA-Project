package org.example;

import java.time.LocalDate;

public class Book {
    String title;
    String author;
    boolean available;
    LocalDate dueDate;

    Book(String title, String author){
        this.title = title;
        this.author = author;
        this.available = true;
    }

    public String getTitle(){
        return title;
    }

    public String getAuthor(){
        return author;
    }

    public boolean getAvailable() {
        return available;
    }

    public void setAvailable(boolean avail){
        this.available = avail;
    }

    public LocalDate getDueDate(){
        return dueDate;
    }

    public void setDueDate(LocalDate date){
        this.dueDate = date;
    }

}
