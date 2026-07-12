package main;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import database.DatabaseConfig;
import database.DatabaseInitializer;
import model.Book;
import model.BorrowRecord;
import model.Librarian;
import model.Member;
import service.AuthService;
import service.BookService;
import service.BorrowService;
import service.MemberService;
import service.ReportService;
import util.ConsoleUtil;
import util.CSVExporter;

public class LibraryApp {

    private static final String EXPORT_DIR = "exports";

    private final Scanner scanner;
    private final AuthService authService;
    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final ReportService reportService;

    public LibraryApp() {
        this.scanner = new Scanner(System.in);
        this.authService = new AuthService();
        this.bookService = new BookService();
        this.memberService = new MemberService();
        this.borrowService = new BorrowService();
        this.reportService = new ReportService();
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { DatabaseConfig.closeConnection(); } catch (Exception ignored) {}
        }));

        try {
            DatabaseInitializer.initialize();
            LibraryApp app = new LibraryApp();
            app.printWelcomeBanner();
            app.runLoginMenu();
        } catch (Exception e) {
            ConsoleUtil.printError("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { DatabaseConfig.closeConnection(); } catch (Exception ignored) {}
        }
    }

    private void printWelcomeBanner() {
        System.out.println();
        System.out.println("  =============================================");
        System.out.println("       LIBRARY MANAGEMENT SYSTEM");
        System.out.println("  Manage Books | Members | Borrows | Reports");
        System.out.println("  =============================================");
        System.out.println();
    }

    private void runLoginMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- LOGIN MENU ---");
            System.out.println("  1. Register as Librarian");
            System.out.println("  2. Login");
            System.out.println("  3. Exit");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: handleRegister(); break;
                case 2: handleLogin(); break;
                case 3:
                    ConsoleUtil.printInfo("Thank you for using Library Management System. Goodbye!");
                    running = false;
                    break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-3.");
            }
        }
    }

    private void handleRegister() {
        ConsoleUtil.printHeader("REGISTER NEW LIBRARIAN");
        try {
            String username = ConsoleUtil.readString(scanner, "Enter username: ");
            String password = ConsoleUtil.readString(scanner, "Enter password: ");
            String fullName = ConsoleUtil.readString(scanner, "Enter full name: ");
            String email = ConsoleUtil.readString(scanner, "Enter email: ");

            authService.register(username, password, fullName, email);
            ConsoleUtil.printSuccess("Registration successful! You can now login.");
        } catch (Exception e) {
            ConsoleUtil.printError("Registration failed: " + e.getMessage());
        }
    }

    private void handleLogin() {
        ConsoleUtil.printHeader("LIBRARIAN LOGIN");
        try {
            String username = ConsoleUtil.readString(scanner, "Enter username: ");
            String password = ConsoleUtil.readString(scanner, "Enter password: ");

            Librarian librarian = authService.login(username, password);
            ConsoleUtil.printSuccess("Welcome, " + librarian.getFullName() + "!");
            runMainMenu();
        } catch (Exception e) {
            ConsoleUtil.printError("Login failed: " + e.getMessage());
        }
    }

    private void runMainMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            Librarian current = authService.getCurrentUser();
            String username = (current != null) ? current.getUsername() : "Unknown";

            System.out.println();
            System.out.println("--- MAIN MENU --- (Logged in as: " + username + ")");
            System.out.println("  1. Book Management");
            System.out.println("  2. Member Management");
            System.out.println("  3. Borrow & Return");
            System.out.println("  4. Reports");
            System.out.println("  5. Export to CSV");
            System.out.println("  6. Logout");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: runBookMenu(); break;
                case 2: runMemberMenu(); break;
                case 3: runBorrowMenu(); break;
                case 4: runReportsMenu(); break;
                case 5: runExportMenu(); break;
                case 6:
                    authService.logout();
                    ConsoleUtil.printSuccess("Logged out successfully.");
                    loggedIn = false;
                    break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-6.");
            }
        }
    }

    private void runBookMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- BOOK MANAGEMENT ---");
            System.out.println("  1. Add Book");
            System.out.println("  2. View All Books");
            System.out.println("  3. Search Book");
            System.out.println("  4. Update Book");
            System.out.println("  5. Delete Book");
            System.out.println("  6. Back");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: handleAddBook(); break;
                case 2: handleViewAllBooks(); break;
                case 3: handleSearchBook(); break;
                case 4: handleUpdateBook(); break;
                case 5: handleDeleteBook(); break;
                case 6: running = false; break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-6.");
            }
        }
    }

    private void handleAddBook() {
        ConsoleUtil.printHeader("ADD NEW BOOK");
        try {
            String title = ConsoleUtil.readString(scanner, "Enter title: ");
            String author = ConsoleUtil.readString(scanner, "Enter author: ");
            String genre = ConsoleUtil.readString(scanner, "Enter genre: ");
            String isbn = ConsoleUtil.readString(scanner, "Enter ISBN: ");
            int quantity = ConsoleUtil.readInt(scanner, "Enter quantity: ");

            bookService.addBook(title, author, genre, isbn, quantity);
            ConsoleUtil.printSuccess("Book added successfully!");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to add book: " + e.getMessage());
        }
    }

    private void handleViewAllBooks() {
        ConsoleUtil.printHeader("ALL BOOKS");
        try {
            List<Book> books = bookService.getAllBooks();
            if (books.isEmpty()) {
                ConsoleUtil.printInfo("No books found in the library.");
            } else {
                ConsoleUtil.printBookTable(books);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to retrieve books: " + e.getMessage());
        }
    }

    private void handleSearchBook() {
        ConsoleUtil.printHeader("SEARCH BOOKS");
        try {
            String keyword = ConsoleUtil.readString(scanner, "Enter search keyword (title/author/genre/ISBN): ");
            List<Book> results = bookService.searchBooks(keyword);
            if (results.isEmpty()) {
                ConsoleUtil.printInfo("No books found matching '" + keyword + "'.");
            } else {
                ConsoleUtil.printInfo("Found " + results.size() + " book(s):");
                ConsoleUtil.printBookTable(results);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Search failed: " + e.getMessage());
        }
    }

    private void handleUpdateBook() {
        ConsoleUtil.printHeader("UPDATE BOOK");
        try {
            int bookId = ConsoleUtil.readInt(scanner, "Enter Book ID to update: ");
            Book book = bookService.getBookById(bookId);
            if (book == null) {
                ConsoleUtil.printError("Book with ID " + bookId + " not found.");
                return;
            }

            ConsoleUtil.printInfo("Current: " + book.getTitle() + " | " + book.getAuthor()
                    + " | " + book.getGenre() + " | " + book.getIsbn() + " | Qty: " + book.getQuantity());
            ConsoleUtil.printInfo("Press Enter to keep current value.");

            String title = readOptional("New title [" + book.getTitle() + "]: ", book.getTitle());
            String author = readOptional("New author [" + book.getAuthor() + "]: ", book.getAuthor());
            String genre = readOptional("New genre [" + book.getGenre() + "]: ", book.getGenre());
            String isbn = readOptional("New ISBN [" + book.getIsbn() + "]: ", book.getIsbn());

            System.out.print("New quantity [" + book.getQuantity() + "]: ");
            String qtyStr = scanner.nextLine().trim();
            int quantity = qtyStr.isEmpty() ? book.getQuantity() : Integer.parseInt(qtyStr);

            bookService.updateBook(bookId, title, author, genre, isbn, quantity);
            ConsoleUtil.printSuccess("Book updated successfully!");
        } catch (NumberFormatException e) {
            ConsoleUtil.printError("Invalid number format. Update cancelled.");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to update book: " + e.getMessage());
        }
    }

    private void handleDeleteBook() {
        ConsoleUtil.printHeader("DELETE BOOK");
        try {
            int bookId = ConsoleUtil.readInt(scanner, "Enter Book ID to delete: ");
            Book book = bookService.getBookById(bookId);
            if (book == null) {
                ConsoleUtil.printError("Book with ID " + bookId + " not found.");
                return;
            }

            ConsoleUtil.printWarning("You are about to delete: " + book.getTitle() + " by " + book.getAuthor());
            String confirm = ConsoleUtil.readString(scanner, "Are you sure? (Y/N): ");
            if (confirm.equalsIgnoreCase("Y")) {
                bookService.deleteBook(bookId);
                ConsoleUtil.printSuccess("Book deleted successfully!");
            } else {
                ConsoleUtil.printInfo("Deletion cancelled.");
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to delete book: " + e.getMessage());
        }
    }

    private void runMemberMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- MEMBER MANAGEMENT ---");
            System.out.println("  1. Register Member");
            System.out.println("  2. View All Members");
            System.out.println("  3. Search Member");
            System.out.println("  4. Update Member");
            System.out.println("  5. Delete Member");
            System.out.println("  6. Back");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: handleAddMember(); break;
                case 2: handleViewAllMembers(); break;
                case 3: handleSearchMember(); break;
                case 4: handleUpdateMember(); break;
                case 5: handleDeleteMember(); break;
                case 6: running = false; break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-6.");
            }
        }
    }

    private void handleAddMember() {
        ConsoleUtil.printHeader("REGISTER NEW MEMBER");
        try {
            String name = ConsoleUtil.readString(scanner, "Enter member name: ");
            String email = ConsoleUtil.readString(scanner, "Enter email: ");
            String phone = ConsoleUtil.readString(scanner, "Enter phone number: ");

            memberService.addMember(name, email, phone);
            ConsoleUtil.printSuccess("Member registered successfully!");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to register member: " + e.getMessage());
        }
    }

    private void handleViewAllMembers() {
        ConsoleUtil.printHeader("ALL MEMBERS");
        try {
            List<Member> members = memberService.getAllMembers();
            if (members.isEmpty()) {
                ConsoleUtil.printInfo("No members found.");
            } else {
                ConsoleUtil.printMemberTable(members);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to retrieve members: " + e.getMessage());
        }
    }

    private void handleSearchMember() {
        ConsoleUtil.printHeader("SEARCH MEMBERS");
        try {
            String keyword = ConsoleUtil.readString(scanner, "Enter search keyword (name/email/phone): ");
            List<Member> results = memberService.searchMembers(keyword);
            if (results.isEmpty()) {
                ConsoleUtil.printInfo("No members found matching '" + keyword + "'.");
            } else {
                ConsoleUtil.printInfo("Found " + results.size() + " member(s):");
                ConsoleUtil.printMemberTable(results);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Search failed: " + e.getMessage());
        }
    }

    private void handleUpdateMember() {
        ConsoleUtil.printHeader("UPDATE MEMBER");
        try {
            int memberId = ConsoleUtil.readInt(scanner, "Enter Member ID to update: ");
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                ConsoleUtil.printError("Member with ID " + memberId + " not found.");
                return;
            }

            ConsoleUtil.printInfo("Current: " + member.getName() + " | " + member.getEmail() + " | " + member.getPhone());
            ConsoleUtil.printInfo("Press Enter to keep current value.");

            String name = readOptional("New name [" + member.getName() + "]: ", member.getName());
            String email = readOptional("New email [" + member.getEmail() + "]: ", member.getEmail());
            String phone = readOptional("New phone [" + member.getPhone() + "]: ", member.getPhone());

            memberService.updateMember(memberId, name, email, phone);
            ConsoleUtil.printSuccess("Member updated successfully!");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to update member: " + e.getMessage());
        }
    }

    private void handleDeleteMember() {
        ConsoleUtil.printHeader("DELETE MEMBER");
        try {
            int memberId = ConsoleUtil.readInt(scanner, "Enter Member ID to delete: ");
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                ConsoleUtil.printError("Member with ID " + memberId + " not found.");
                return;
            }

            ConsoleUtil.printWarning("You are about to delete: " + member.getName() + " (" + member.getEmail() + ")");
            String confirm = ConsoleUtil.readString(scanner, "Are you sure? (Y/N): ");
            if (confirm.equalsIgnoreCase("Y")) {
                memberService.deleteMember(memberId);
                ConsoleUtil.printSuccess("Member deleted successfully!");
            } else {
                ConsoleUtil.printInfo("Deletion cancelled.");
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to delete member: " + e.getMessage());
        }
    }

    private void runBorrowMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- BORROW & RETURN ---");
            System.out.println("  1. Issue Book");
            System.out.println("  2. Return Book");
            System.out.println("  3. View Borrow History");
            System.out.println("  4. View Active Borrows");
            System.out.println("  5. View Overdue Books");
            System.out.println("  6. Back");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: handleIssueBook(); break;
                case 2: handleReturnBook(); break;
                case 3: handleViewBorrowHistory(); break;
                case 4: handleViewActiveBorrows(); break;
                case 5: handleViewOverdueBooks(); break;
                case 6: running = false; break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-6.");
            }
        }
    }

    private void handleIssueBook() {
        ConsoleUtil.printHeader("ISSUE BOOK");
        try {
            int bookId = ConsoleUtil.readInt(scanner, "Enter Book ID: ");
            int memberId = ConsoleUtil.readInt(scanner, "Enter Member ID: ");

            BorrowRecord record = borrowService.issueBook(bookId, memberId);
            ConsoleUtil.printSuccess("Book issued successfully!");
            ConsoleUtil.printInfo("  Record ID  : " + record.getRecordId());
            ConsoleUtil.printInfo("  Issue Date : " + record.getBorrowDate());
            ConsoleUtil.printInfo("  Due Date   : " + record.getDueDate());
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to issue book: " + e.getMessage());
        }
    }

    private void handleReturnBook() {
        ConsoleUtil.printHeader("RETURN BOOK");
        try {
            int recordId = ConsoleUtil.readInt(scanner, "Enter Borrow Record ID: ");

            BorrowRecord record = borrowService.returnBook(recordId);
            ConsoleUtil.printSuccess("Book returned successfully!");
            ConsoleUtil.printInfo("  Return Date: " + record.getReturnDate());

            double fine = record.getFineAmount();
            if (fine > 0) {
                ConsoleUtil.printWarning("  Fine Amount: $" + String.format("%.2f", fine));
            } else {
                ConsoleUtil.printInfo("  Fine       : None (returned on time)");
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to return book: " + e.getMessage());
        }
    }

    private void handleViewBorrowHistory() {
        ConsoleUtil.printHeader("BORROW HISTORY");
        try {
            List<BorrowRecord> records = borrowService.getBorrowHistory();
            if (records.isEmpty()) {
                ConsoleUtil.printInfo("No borrow records found.");
            } else {
                ConsoleUtil.printBorrowTable(records);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to retrieve borrow history: " + e.getMessage());
        }
    }

    private void handleViewActiveBorrows() {
        ConsoleUtil.printHeader("ACTIVE BORROWS");
        try {
            List<BorrowRecord> records = borrowService.getActiveBorrows();
            if (records.isEmpty()) {
                ConsoleUtil.printInfo("No active borrows found.");
            } else {
                ConsoleUtil.printBorrowTable(records);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to retrieve active borrows: " + e.getMessage());
        }
    }

    private void handleViewOverdueBooks() {
        ConsoleUtil.printHeader("OVERDUE BOOKS");
        try {
            List<BorrowRecord> records = borrowService.getOverdueBooks();
            if (records.isEmpty()) {
                ConsoleUtil.printSuccess("No overdue books! All books returned on time.");
            } else {
                ConsoleUtil.printWarning("Overdue books: " + records.size());
                ConsoleUtil.printBorrowTable(records);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to retrieve overdue books: " + e.getMessage());
        }
    }

    private void runReportsMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- REPORTS ---");
            System.out.println("  1. Total Books Report");
            System.out.println("  2. Available Books Report");
            System.out.println("  3. Borrowed Books Report");
            System.out.println("  4. Total Members Report");
            System.out.println("  5. Overdue Books Report");
            System.out.println("  6. Fine Collection Report");
            System.out.println("  7. Full Report");
            System.out.println("  8. Back");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: handleTotalBooksReport(); break;
                case 2: handleAvailableBooksReport(); break;
                case 3: handleBorrowedBooksReport(); break;
                case 4: handleTotalMembersReport(); break;
                case 5: handleOverdueBooksReport(); break;
                case 6: handleFineCollectionReport(); break;
                case 7: handleFullReport(); break;
                case 8: running = false; break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-8.");
            }
        }
    }

    private void handleTotalBooksReport() {
        ConsoleUtil.printHeader("TOTAL BOOKS REPORT");
        try {
            List<Book> books = bookService.getAllBooks();
            ConsoleUtil.printInfo("Total number of books in library: " + books.size());
            if (!books.isEmpty()) {
                ConsoleUtil.printBookTable(books);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate report: " + e.getMessage());
        }
    }

    private void handleAvailableBooksReport() {
        ConsoleUtil.printHeader("AVAILABLE BOOKS REPORT");
        try {
            List<Book> books = bookService.getAvailableBooks();
            ConsoleUtil.printInfo("Total available books: " + books.size());
            if (!books.isEmpty()) {
                ConsoleUtil.printBookTable(books);
            } else {
                ConsoleUtil.printWarning("No books currently available.");
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate report: " + e.getMessage());
        }
    }

    private void handleBorrowedBooksReport() {
        ConsoleUtil.printHeader("BORROWED BOOKS REPORT");
        try {
            List<BorrowRecord> records = borrowService.getActiveBorrows();
            ConsoleUtil.printInfo("Total currently borrowed books: " + records.size());
            if (!records.isEmpty()) {
                ConsoleUtil.printBorrowTable(records);
            } else {
                ConsoleUtil.printInfo("No books currently borrowed.");
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate report: " + e.getMessage());
        }
    }

    private void handleTotalMembersReport() {
        ConsoleUtil.printHeader("TOTAL MEMBERS REPORT");
        try {
            List<Member> members = memberService.getAllMembers();
            ConsoleUtil.printInfo("Total registered members: " + members.size());
            if (!members.isEmpty()) {
                ConsoleUtil.printMemberTable(members);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate report: " + e.getMessage());
        }
    }

    private void handleOverdueBooksReport() {
        ConsoleUtil.printHeader("OVERDUE BOOKS REPORT");
        try {
            List<BorrowRecord> records = borrowService.getOverdueBooks();
            ConsoleUtil.printInfo("Total overdue books: " + records.size());
            if (!records.isEmpty()) {
                ConsoleUtil.printBorrowTable(records);
            } else {
                ConsoleUtil.printSuccess("No overdue books! All returns are on time.");
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate report: " + e.getMessage());
        }
    }

    private void handleFineCollectionReport() {
        ConsoleUtil.printHeader("FINE COLLECTION REPORT");
        try {
            double totalFines = reportService.getTotalFineCollected();
            ConsoleUtil.printInfo("Total fines collected: $" + String.format("%.2f", totalFines));
            ConsoleUtil.printSeparator();

            Map<String, Double> fineByMember = reportService.getFineCollectionByMember();
            if (fineByMember.isEmpty()) {
                ConsoleUtil.printInfo("No fines collected from any member.");
            } else {
                ConsoleUtil.printInfo("Fine breakdown by member:");
                ConsoleUtil.printSeparator();
                System.out.printf("  %-30s %15s%n", "Member", "Fine Amount");
                ConsoleUtil.printSeparator();
                for (Map.Entry<String, Double> entry : fineByMember.entrySet()) {
                    System.out.printf("  %-30s $%14.2f%n", entry.getKey(), entry.getValue());
                }
                ConsoleUtil.printSeparator();
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate report: " + e.getMessage());
        }
    }

    private void handleFullReport() {
        try {
            reportService.generateFullReport();
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to generate full report: " + e.getMessage());
        }
    }

    private void runExportMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- EXPORT TO CSV ---");
            System.out.println("  1. Export Books");
            System.out.println("  2. Export Members");
            System.out.println("  3. Export Borrow Records");
            System.out.println("  4. Back");

            int choice = ConsoleUtil.readInt(scanner, "Enter your choice: ");
            switch (choice) {
                case 1: handleExportBooks(); break;
                case 2: handleExportMembers(); break;
                case 3: handleExportBorrowRecords(); break;
                case 4: running = false; break;
                default: ConsoleUtil.printWarning("Invalid choice. Please select 1-4.");
            }
        }
    }

    private void handleExportBooks() {
        ConsoleUtil.printHeader("EXPORT BOOKS TO CSV");
        try {
            ensureExportDirectory();
            List<Book> books = bookService.getAllBooks();
            if (books.isEmpty()) {
                ConsoleUtil.printWarning("No books to export.");
                return;
            }
            String filePath = EXPORT_DIR + File.separator + "books.csv";
            CSVExporter.exportBooks(books, filePath);
            ConsoleUtil.printSuccess("Books exported to: " + filePath + " (" + books.size() + " records)");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to export books: " + e.getMessage());
        }
    }

    private void handleExportMembers() {
        ConsoleUtil.printHeader("EXPORT MEMBERS TO CSV");
        try {
            ensureExportDirectory();
            List<Member> members = memberService.getAllMembers();
            if (members.isEmpty()) {
                ConsoleUtil.printWarning("No members to export.");
                return;
            }
            String filePath = EXPORT_DIR + File.separator + "members.csv";
            CSVExporter.exportMembers(members, filePath);
            ConsoleUtil.printSuccess("Members exported to: " + filePath + " (" + members.size() + " records)");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to export members: " + e.getMessage());
        }
    }

    private void handleExportBorrowRecords() {
        ConsoleUtil.printHeader("EXPORT BORROW RECORDS TO CSV");
        try {
            ensureExportDirectory();
            List<BorrowRecord> records = borrowService.getBorrowHistory();
            if (records.isEmpty()) {
                ConsoleUtil.printWarning("No borrow records to export.");
                return;
            }
            String filePath = EXPORT_DIR + File.separator + "borrow_records.csv";
            CSVExporter.exportBorrowRecords(records, filePath);
            ConsoleUtil.printSuccess("Borrow records exported to: " + filePath + " (" + records.size() + " records)");
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to export borrow records: " + e.getMessage());
        }
    }

    private void ensureExportDirectory() {
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private String readOptional(String prompt, String defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }
}
