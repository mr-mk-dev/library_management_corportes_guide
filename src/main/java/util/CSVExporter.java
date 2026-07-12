package util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import model.Book;
import model.Member;
import model.BorrowRecord;

public class CSVExporter {

    private CSVExporter() {
    }

    public static void exportBooks(List<Book> books, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("Book ID,Title,Author,Genre,ISBN,Quantity,Available Quantity,Added At");
            writer.newLine();

            for (Book book : books) {
                writer.write(String.format("%d,%s,%s,%s,%s,%d,%d,%s",
                    book.getBookId(),
                    escapeCSV(book.getTitle()),
                    escapeCSV(book.getAuthor()),
                    escapeCSV(book.getGenre() != null ? book.getGenre() : ""),
                    escapeCSV(book.getIsbn()),
                    book.getQuantity(),
                    book.getAvailableQuantity(),
                    book.getAddedAt() != null ? book.getAddedAt().toString() : ""
                ));
                writer.newLine();
            }
        }
    }

    public static void exportMembers(List<Member> members, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("Member ID,Name,Email,Phone,Membership Date,Created At");
            writer.newLine();

            for (Member member : members) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s",
                    member.getMemberId(),
                    escapeCSV(member.getName()),
                    escapeCSV(member.getEmail()),
                    escapeCSV(member.getPhone() != null ? member.getPhone() : ""),
                    member.getMembershipDate() != null ? member.getMembershipDate().toString() : "",
                    member.getCreatedAt() != null ? member.getCreatedAt().toString() : ""
                ));
                writer.newLine();
            }
        }
    }

    public static void exportBorrowRecords(List<BorrowRecord> records, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("Record ID,Book ID,Book Title,Member ID,Member Name,Borrow Date,Due Date,Return Date,Fine Amount,Status");
            writer.newLine();

            for (BorrowRecord record : records) {
                writer.write(String.format("%d,%d,%s,%d,%s,%s,%s,%s,%.2f,%s",
                    record.getRecordId(),
                    record.getBookId(),
                    escapeCSV(record.getBookTitle() != null ? record.getBookTitle() : ""),
                    record.getMemberId(),
                    escapeCSV(record.getMemberName() != null ? record.getMemberName() : ""),
                    record.getBorrowDate() != null ? record.getBorrowDate().toString() : "",
                    record.getDueDate() != null ? record.getDueDate().toString() : "",
                    record.getReturnDate() != null ? record.getReturnDate().toString() : "",
                    record.getFineAmount(),
                    record.getStatus() != null ? record.getStatus() : ""
                ));
                writer.newLine();
            }
        }
    }

    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
