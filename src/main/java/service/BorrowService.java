package service;

import dao.BookDAO;
import dao.BorrowDAO;
import dao.MemberDAO;
import exception.BookNotAvailableException;
import exception.BookNotFoundException;
import exception.MemberNotFoundException;
import model.Book;
import model.BorrowRecord;
import model.Member;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class BorrowService {

    private final BorrowDAO borrowDAO;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;

    public static final int BORROW_PERIOD_DAYS = 14;
    public static final double FINE_PER_DAY = 2.0;

    public BorrowService() {
        this.borrowDAO = new BorrowDAO();
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
    }

    public BorrowRecord issueBook(int bookId, int memberId)
            throws BookNotFoundException, MemberNotFoundException,
                   BookNotAvailableException, SQLException {

        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID " + bookId + " not found.");
        }

        Member member = memberDAO.getMemberById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found.");
        }

        if (book.getAvailableQuantity() <= 0) {
            throw new BookNotAvailableException(
                    "Book '" + book.getTitle() + "' is not currently available for borrowing.");
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(BORROW_PERIOD_DAYS);

        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setMemberId(memberId);
        record.setBorrowDate(Date.valueOf(today));
        record.setDueDate(Date.valueOf(dueDate));
        record.setStatus("BORROWED");
        record.setFineAmount(0.0);

        borrowDAO.issueBorrow(record);
        bookDAO.updateAvailability(bookId, -1);

        return record;
    }

    public BorrowRecord returnBook(int recordId) throws BookNotFoundException, SQLException {

        BorrowRecord record = borrowDAO.getRecordById(recordId);
        if (record == null) {
            throw new BookNotFoundException("Borrow record with ID " + recordId + " not found.");
        }

        if ("RETURNED".equalsIgnoreCase(record.getStatus())) {
            throw new BookNotFoundException(
                    "Borrow record with ID " + recordId + " has already been returned.");
        }

        Date today = Date.valueOf(LocalDate.now());
        double fine = calculateFine(record.getDueDate(), today);

        borrowDAO.returnBook(recordId, today, fine);
        bookDAO.updateAvailability(record.getBookId(), +1);

        record.setReturnDate(today);
        record.setFineAmount(fine);
        record.setStatus("RETURNED");

        return record;
    }

    public double calculateFine(Date dueDate, Date returnDate) {
        LocalDate due = dueDate.toLocalDate();
        LocalDate returned = returnDate.toLocalDate();

        if (returned.isAfter(due)) {
            long overdueDays = ChronoUnit.DAYS.between(due, returned);
            return overdueDays * FINE_PER_DAY;
        }

        return 0.0;
    }

    public List<BorrowRecord> getBorrowHistory() throws SQLException {
        return borrowDAO.getBorrowHistory();
    }

    public List<BorrowRecord> getActiveBorrows() throws SQLException {
        return borrowDAO.getActiveBorrows();
    }

    public List<BorrowRecord> getOverdueBooks() throws SQLException {
        Date today = Date.valueOf(LocalDate.now());
        List<BorrowRecord> overdueRecords = borrowDAO.getOverdueRecords(today);

        for (BorrowRecord record : overdueRecords) {
            double currentFine = calculateFine(record.getDueDate(), today);
            record.setFineAmount(currentFine);
        }

        return overdueRecords;
    }

    public List<BorrowRecord> getBorrowsByMember(int memberId) throws SQLException {
        return borrowDAO.getBorrowsByMember(memberId);
    }

    public List<BorrowRecord> getBorrowsByBook(int bookId) throws SQLException {
        return borrowDAO.getBorrowsByBook(bookId);
    }
}
