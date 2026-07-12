package service;

import dao.BookDAO;
import dao.BorrowDAO;
import dao.MemberDAO;
import model.Book;
import model.BorrowRecord;
import model.Member;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final BorrowDAO borrowDAO;

    public ReportService() {
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
        this.borrowDAO = new BorrowDAO();
    }

    public int getTotalBooks() throws SQLException {
        return bookDAO.getTotalBookCount();
    }

    public List<Book> getAvailableBooks() throws SQLException {
        return bookDAO.getAvailableBooks();
    }

    public List<BorrowRecord> getBorrowedBooks() throws SQLException {
        return borrowDAO.getActiveBorrows();
    }

    public int getTotalMembers() throws SQLException {
        return memberDAO.getTotalMemberCount();
    }

    public List<BorrowRecord> getOverdueBooks() throws SQLException {
        Date today = Date.valueOf(LocalDate.now());
        return borrowDAO.getOverdueRecords(today);
    }

    public double getTotalFineCollected() throws SQLException {
        return borrowDAO.getTotalFineCollected();
    }

    public Map<String, Double> getFineCollectionByMember() throws SQLException {
        HashMap<String, Double> fineMap = new HashMap<>();

        List<BorrowRecord> allRecords = borrowDAO.getBorrowHistory();

        for (BorrowRecord record : allRecords) {
            if ("RETURNED".equalsIgnoreCase(record.getStatus()) && record.getFineAmount() > 0) {
                Member member = memberDAO.getMemberById(record.getMemberId());
                if (member != null) {
                    String memberName = member.getName();
                    fineMap.put(memberName, fineMap.getOrDefault(memberName, 0.0) + record.getFineAmount());
                }
            }
        }

        return fineMap;
    }

    public void generateFullReport() throws SQLException {
        String separator = "=".repeat(70);
        String subSeparator = "-".repeat(70);

        System.out.println();
        System.out.println(separator);
        System.out.println("              LIBRARY MANAGEMENT SYSTEM - FULL REPORT");
        System.out.println(separator);
        System.out.println();

        int totalBooks = getTotalBooks();
        System.out.println("  BOOK STATISTICS");
        System.out.println(subSeparator);
        System.out.println("  Total Books in Catalog : " + totalBooks);

        ArrayList<Book> availableBooks = new ArrayList<>(getAvailableBooks());
        System.out.println("  Books Available        : " + availableBooks.size());
        System.out.println();

        if (!availableBooks.isEmpty()) {
            System.out.println("  Available Books:");
            System.out.printf("  %-6s %-30s %-20s %-15s %-5s%n",
                    "ID", "Title", "Author", "ISBN", "Qty");
            System.out.println("  " + "-".repeat(68));
            for (Book book : availableBooks) {
                System.out.printf("  %-6d %-30s %-20s %-15s %-5d%n",
                        book.getBookId(),
                        truncate(book.getTitle(), 28),
                        truncate(book.getAuthor(), 18),
                        book.getIsbn(),
                        book.getAvailableQuantity());
            }
        }
        System.out.println();
        ArrayList<BorrowRecord> borrowedBooks = new ArrayList<>(getBorrowedBooks());
        System.out.println("  BORROWED BOOKS");
        System.out.println(subSeparator);
        System.out.println("  Currently Borrowed     : " + borrowedBooks.size());
        System.out.println();

        if (!borrowedBooks.isEmpty()) {
            System.out.printf("  %-8s %-8s %-10s %-12s %-12s %-10s%n",
                    "RecordID", "BookID", "MemberID", "BorrowDate", "DueDate", "Status");
            System.out.println("  " + "-".repeat(68));
            for (BorrowRecord record : borrowedBooks) {
                System.out.printf("  %-8d %-8d %-10d %-12s %-12s %-10s%n",
                        record.getRecordId(),
                        record.getBookId(),
                        record.getMemberId(),
                        record.getBorrowDate(),
                        record.getDueDate(),
                        record.getStatus());
            }
        }
        System.out.println();

        int totalMembers = getTotalMembers();
        System.out.println("  MEMBER STATISTICS");
        System.out.println(subSeparator);
        System.out.println("  Total Registered Members : " + totalMembers);
        System.out.println();

        ArrayList<BorrowRecord> overdueBooks = new ArrayList<>(getOverdueBooks());
        System.out.println("  OVERDUE BOOKS");
        System.out.println(subSeparator);
        System.out.println("  Total Overdue Records    : " + overdueBooks.size());
        System.out.println();

        if (!overdueBooks.isEmpty()) {
            Date today = Date.valueOf(LocalDate.now());
            System.out.printf("  %-8s %-8s %-10s %-12s %-12s %-10s%n",
                    "RecordID", "BookID", "MemberID", "DueDate", "DaysOverdue", "Fine");
            System.out.println("  " + "-".repeat(68));
            for (BorrowRecord record : overdueBooks) {
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(
                        record.getDueDate().toLocalDate(), today.toLocalDate());
                double fine = daysOverdue * BorrowService.FINE_PER_DAY;
                System.out.printf("  %-8d %-8d %-10d %-12s %-12d %-10.2f%n",
                        record.getRecordId(),
                        record.getBookId(),
                        record.getMemberId(),
                        record.getDueDate(),
                        daysOverdue,
                        fine);
            }
        }
        System.out.println();

        double totalFine = getTotalFineCollected();
        System.out.println("  FINE COLLECTION");
        System.out.println(subSeparator);
        System.out.printf("  Total Fines Collected    : %.2f%n", totalFine);
        System.out.println();

        HashMap<String, Double> fineByMember = new HashMap<>(getFineCollectionByMember());
        if (!fineByMember.isEmpty()) {
            System.out.println("  Fine Breakdown by Member:");
            System.out.printf("  %-30s %-15s%n", "Member Name", "Total Fine");
            System.out.println("  " + "-".repeat(45));
            for (Map.Entry<String, Double> entry : fineByMember.entrySet()) {
                System.out.printf("  %-30s %-15.2f%n",
                        truncate(entry.getKey(), 28),
                        entry.getValue());
            }
        } else {
            System.out.println("  No fines collected yet.");
        }

        System.out.println();
        System.out.println(separator);
        System.out.println("                      END OF REPORT");
        System.out.println(separator);
        System.out.println();
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
