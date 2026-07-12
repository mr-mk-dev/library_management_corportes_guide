package service;

import dao.BookDAO;
import dao.BorrowDAO;
import exception.BookNotFoundException;
import exception.InvalidInputException;
import model.Book;

import java.sql.SQLException;
import java.util.List;

public class BookService {

    private final BookDAO bookDAO;
    private final BorrowDAO borrowDAO;

    public BookService() {
        this.bookDAO = new BookDAO();
        this.borrowDAO = new BorrowDAO();
    }

    public void addBook(String title, String author, String genre, String isbn, int quantity)
            throws InvalidInputException, SQLException {

        if (!util.InputValidator.isNonEmpty(title)) {
            throw new InvalidInputException("Book title cannot be empty.");
        }
        if (!util.InputValidator.isNonEmpty(author)) {
            throw new InvalidInputException("Author name cannot be empty.");
        }
        if (!util.InputValidator.isNonEmpty(isbn)) {
            throw new InvalidInputException("ISBN cannot be empty.");
        }

        if (!util.InputValidator.isValidISBN(isbn)) {
            throw new InvalidInputException("Invalid ISBN format: " + isbn);
        }

        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be a positive integer.");
        }

        if (bookDAO.getBookByISBN(isbn) != null) {
            throw new InvalidInputException("A book with ISBN '" + isbn + "' already exists.");
        }

        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        book.setIsbn(isbn);
        book.setQuantity(quantity);
        book.setAvailableQuantity(quantity);

        bookDAO.addBook(book);
    }

    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }

    public Book getBookById(int bookId) throws BookNotFoundException, SQLException {
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID " + bookId + " not found.");
        }
        return book;
    }

    public List<Book> searchBooks(String keyword) throws InvalidInputException, SQLException {
        if (!util.InputValidator.isNonEmpty(keyword)) {
            throw new InvalidInputException("Search keyword cannot be empty.");
        }
        return bookDAO.searchBooks(keyword);
    }

    public void updateBook(int bookId, String title, String author, String genre,
                           String isbn, int quantity)
            throws BookNotFoundException, InvalidInputException, SQLException {

        Book existingBook = bookDAO.getBookById(bookId);
        if (existingBook == null) {
            throw new BookNotFoundException("Book with ID " + bookId + " not found.");
        }

        if (!util.InputValidator.isNonEmpty(title)) {
            throw new InvalidInputException("Book title cannot be empty.");
        }
        if (!util.InputValidator.isNonEmpty(author)) {
            throw new InvalidInputException("Author name cannot be empty.");
        }
        if (!util.InputValidator.isNonEmpty(isbn)) {
            throw new InvalidInputException("ISBN cannot be empty.");
        }
        if (!util.InputValidator.isValidISBN(isbn)) {
            throw new InvalidInputException("Invalid ISBN format: " + isbn);
        }
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be a positive integer.");
        }

        if (!isbn.equals(existingBook.getIsbn())) {
            Book isbnBook = bookDAO.getBookByISBN(isbn);
            if (isbnBook != null) {
                throw new InvalidInputException("A book with ISBN '" + isbn + "' already exists.");
            }
        }

        int quantityDifference = quantity - existingBook.getQuantity();
        int newAvailableQuantity = existingBook.getAvailableQuantity() + quantityDifference;

        if (newAvailableQuantity < 0) {
            int borrowedCount = existingBook.getQuantity() - existingBook.getAvailableQuantity();
            throw new InvalidInputException(
                    "Cannot reduce quantity below the number of currently borrowed copies ("
                            + borrowedCount + ").");
        }

        existingBook.setTitle(title);
        existingBook.setAuthor(author);
        existingBook.setGenre(genre);
        existingBook.setIsbn(isbn);
        existingBook.setQuantity(quantity);
        existingBook.setAvailableQuantity(newAvailableQuantity);

        bookDAO.updateBook(existingBook);
    }

    public void deleteBook(int bookId)
            throws BookNotFoundException, InvalidInputException, SQLException {

        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID " + bookId + " not found.");
        }

        if (borrowDAO.hasActiveBookBorrows(bookId)) {
            throw new InvalidInputException(
                    "Cannot delete book '" + book.getTitle()
                            + "' because it has active borrow records.");
        }

        bookDAO.deleteBook(bookId);
    }

    public int getTotalBooks() throws SQLException {
        return bookDAO.getTotalBookCount();
    }

    public List<Book> getAvailableBooks() throws SQLException {
        return bookDAO.getAvailableBooks();
    }
}
