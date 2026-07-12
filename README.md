# Library Management System

A console-based Library Management System built with Java, JDBC, and PostgreSQL.

## Features

- **Authentication Module** — Librarian registration, login/logout, SHA-256 password hashing, session management
- **Book Management** — Add, view, search, update, delete books with ISBN validation
- **Member Management** — Register, view, search, update, delete members with email/phone validation
- **Borrow & Return** — Issue books, return books, 14-day borrow period, automatic fine calculation ($2/day)
- **Reports** — Total books, available books, borrowed books, members, overdue books, fine collection
- **CSV Export** — Export books, members, and borrow records to CSV files
- **Database Auto-Setup** — Automatically creates the database and tables on first run

## Technology Stack

| Component | Technology |
|-----------|------------|
| Language | Java 17 |
| Database | PostgreSQL |
| JDBC Driver | PostgreSQL 42.7.3 |
| Build Tool | Maven |
| Password Hashing | SHA-256 |

## Project Structure

```
Library/
├── src/main/java/
│   ├── main/           # Application entry point (LibraryApp.java)
│   ├── model/          # Data models (Book, Member, Librarian, BorrowRecord)
│   ├── dao/            # Data Access Objects (BookDAO, MemberDAO, LibrarianDAO, BorrowDAO)
│   ├── service/        # Business logic (AuthService, BookService, MemberService, BorrowService, ReportService)
│   ├── database/       # Database configuration and initialization
│   ├── exception/      # Custom exceptions
│   └── util/           # Utilities (ConsoleUtil, InputValidator, PasswordUtil, CSVExporter)
├── SQL/
│   └── schema.sql      # PostgreSQL database schema
├── pom.xml             # Maven build configuration
└── README.md
```

## Database Configuration

| Property | Value |
|----------|-------|
| Host | localhost |
| Port | 5432 |
| Database | library |
| Username | manish |
| Password | Manish7200 |

## Setup & Run

### Prerequisites
- Java 17+ (JDK)
- PostgreSQL 14+
- Maven 3.8+

### Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Library
   ```

2. **Ensure PostgreSQL is running**
   ```bash
   sudo systemctl start postgresql
   ```

3. **Build the project**
   ```bash
   mvn clean compile
   ```

4. **Run the application**
   ```bash
   mvn exec:java
   ```

   The application will automatically:
   - Create the `library` database if it doesn't exist
   - Create all required tables if they're missing

5. **First-time setup**: Register a librarian account, then login to access all features.

## Database Schema

### Tables
- **librarians** — Stores librarian credentials (username, hashed password, full name, email)
- **books** — Stores book catalog (title, author, genre, ISBN, quantity, availability)
- **members** — Stores library members (name, email, phone, membership date)
- **borrow_records** — Tracks book borrowing (book_id, member_id, dates, fine, status)

## Custom Exceptions

| Exception | Purpose |
|-----------|---------|
| `AuthenticationException` | Login/registration failures |
| `BookNotFoundException` | Book not found by ID |
| `BookNotAvailableException` | No available copies for borrowing |
| `MemberNotFoundException` | Member not found by ID |
| `InvalidInputException` | Input validation failures |

## Fine Calculation

- Borrow period: **14 days**
- Fine rate: **$2.00 per day** overdue
- Fine is calculated automatically on return
# library_management_corportes_guide
