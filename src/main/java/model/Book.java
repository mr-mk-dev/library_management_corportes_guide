package model;

import java.sql.Timestamp;

public class Book {

    private int bookId;
    private String title;
    private String author;
    private String genre;
    private String isbn;
    private int quantity;
    private int availableQuantity;
    private Timestamp addedAt;

    public Book() {
    }

    public Book(String title, String author, String genre, String isbn,
                int quantity, int availableQuantity) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.isbn = isbn;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
    }

    public Book(int bookId, String title, String author, String genre, String isbn,
                int quantity, int availableQuantity, Timestamp addedAt) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.isbn = isbn;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
        this.addedAt = addedAt;
    }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    public Timestamp getAddedAt() { return addedAt; }
    public void setAddedAt(Timestamp addedAt) { this.addedAt = addedAt; }

    @Override
    public String toString() {
        return String.format(
            "Book[ID=%d | Title='%s' | Author='%s' | Genre='%s' | ISBN='%s' | Qty=%d | Available=%d | Added=%s]",
            bookId, title, author, genre, isbn, quantity, availableQuantity,
            addedAt != null ? addedAt.toString() : "N/A"
        );
    }
}
