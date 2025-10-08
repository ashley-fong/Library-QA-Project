package org.example;

public class Book {
    String title;
    String author;
    boolean available;

    Book(String title, String author){
        this.title = title;
        this.author = author;
        this.available = true;
    }

    public String getTitle(){
        return title;
    }

    public boolean getAvailable() {
        return available;
    }

    public void setAvailable(boolean avail){
        this.available = avail;
    }

}
