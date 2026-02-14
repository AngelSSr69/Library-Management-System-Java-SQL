package com.library.model;

public class Book {
    private int bookId;
    private String title;
    private String author;
    private String isbn;
    private int publishedYear;
    private boolean available;

    public Book(int bookId, String title, String author, String isbn, int publishedYear, boolean available) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.available = available;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getPublishedYear() { return publishedYear; }
    public boolean isAvailable() { return available; } // Standard boolean naming

    public void setBookId(int bookId) { this.bookId = bookId; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setPublishedYear(int publishedYear) { this.publishedYear = publishedYear; }
    public void setAvailable(boolean available) { this.available = available; }
}