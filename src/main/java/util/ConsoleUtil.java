package util;

import java.util.List;
import java.util.Scanner;
import model.Book;
import model.Member;
import model.BorrowRecord;

public class ConsoleUtil {

    private static final int SEPARATOR_WIDTH = 100;

    private ConsoleUtil() {
    }

    public static void printHeader(String title) {
        String border = "=".repeat(SEPARATOR_WIDTH);
        System.out.println();
        System.out.println(border);
        System.out.printf("%" + ((SEPARATOR_WIDTH + title.length()) / 2) + "s%n", title);
        System.out.println(border);
    }

    public static void printSuccess(String message) {
        System.out.println("SUCCESS: " + message);
    }

    public static void printError(String message) {
        System.out.println("ERROR: " + message);
    }

    public static void printWarning(String message) {
        System.out.println("WARNING: " + message);
    }

    public static void printInfo(String message) {
        System.out.println("INFO: " + message);
    }

    public static void printSeparator() {
        System.out.println("-".repeat(SEPARATOR_WIDTH));
    }

    public static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            printError("Invalid number format. Please enter a valid integer.");
            return -1;
        }
    }

    public static String readString(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static void printBookTable(List<Book> books) {
        if (books == null || books.isEmpty()) {
            printInfo("No books found.");
            return;
        }

        String headerFormat = "%-6s %-30s %-22s %-12s %-18s %-5s %-5s";
        String rowFormat    = "%-6d %-30s %-22s %-12s %-18s %-5d %-5d";

        printSeparator();
        System.out.printf(headerFormat + "%n", "ID", "Title", "Author", "Genre", "ISBN", "Qty", "Avail");
        printSeparator();

        for (Book book : books) {
            System.out.printf(rowFormat + "%n",
                book.getBookId(),
                truncate(book.getTitle(), 30),
                truncate(book.getAuthor(), 22),
                truncate(book.getGenre() != null ? book.getGenre() : "N/A", 12),
                truncate(book.getIsbn(), 18),
                book.getQuantity(),
                book.getAvailableQuantity()
            );
        }

        printSeparator();
        printInfo("Total books: " + books.size());
    }

    public static void printMemberTable(List<Member> members) {
        if (members == null || members.isEmpty()) {
            printInfo("No members found.");
            return;
        }

        String headerFormat = "%-6s %-25s %-30s %-15s %-12s";
        String rowFormat    = "%-6d %-25s %-30s %-15s %-12s";

        printSeparator();
        System.out.printf(headerFormat + "%n", "ID", "Name", "Email", "Phone", "Member Since");
        printSeparator();

        for (Member member : members) {
            System.out.printf(rowFormat + "%n",
                member.getMemberId(),
                truncate(member.getName(), 25),
                truncate(member.getEmail(), 30),
                truncate(member.getPhone() != null ? member.getPhone() : "N/A", 15),
                member.getMembershipDate() != null ? member.getMembershipDate().toString() : "N/A"
            );
        }

        printSeparator();
        printInfo("Total members: " + members.size());
    }

    public static void printBorrowTable(List<BorrowRecord> records) {
        if (records == null || records.isEmpty()) {
            printInfo("No borrow records found.");
            return;
        }

        String headerFormat = "%-6s %-25s %-20s %-12s %-12s %-12s %-8s %-10s";
        String rowFormat    = "%-6d %-25s %-20s %-12s %-12s %-12s %-8.2f %-10s";

        printSeparator();
        System.out.printf(headerFormat + "%n", "ID", "Book", "Member", "Borrowed", "Due", "Returned", "Fine", "Status");
        printSeparator();

        for (BorrowRecord record : records) {
            System.out.printf(rowFormat + "%n",
                record.getRecordId(),
                truncate(record.getBookTitle() != null ? record.getBookTitle() : "Book#" + record.getBookId(), 25),
                truncate(record.getMemberName() != null ? record.getMemberName() : "Member#" + record.getMemberId(), 20),
                record.getBorrowDate() != null ? record.getBorrowDate().toString() : "N/A",
                record.getDueDate() != null ? record.getDueDate().toString() : "N/A",
                record.getReturnDate() != null ? record.getReturnDate().toString() : "Not returned",
                record.getFineAmount(),
                record.getStatus() != null ? record.getStatus() : "N/A"
            );
        }

        printSeparator();
        printInfo("Total records: " + records.size());
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 2) + "..";
    }
}
