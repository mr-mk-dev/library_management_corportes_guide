DROP TABLE IF EXISTS borrow_records;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS librarians;

CREATE TABLE librarians (
    librarian_id SERIAL PRIMARY KEY,
    username     VARCHAR(50)  UNIQUE NOT NULL,
    password     VARCHAR(64)  NOT NULL,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(100) UNIQUE NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE books (
    book_id            SERIAL PRIMARY KEY,
    title              VARCHAR(200) NOT NULL,
    author             VARCHAR(150) NOT NULL,
    genre              VARCHAR(50),
    isbn               VARCHAR(20)  UNIQUE NOT NULL,
    quantity           INT NOT NULL DEFAULT 1,
    available_quantity INT NOT NULL DEFAULT 1,
    added_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE members (
    member_id       SERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) UNIQUE NOT NULL,
    phone           VARCHAR(15),
    membership_date DATE DEFAULT CURRENT_DATE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE borrow_records (
    record_id   SERIAL PRIMARY KEY,
    book_id     INT NOT NULL,
    member_id   INT NOT NULL,
    borrow_date DATE NOT NULL DEFAULT CURRENT_DATE,
    due_date    DATE NOT NULL,
    return_date DATE,
    fine_amount DECIMAL(10,2) DEFAULT 0.00,
    status      VARCHAR(10) DEFAULT 'BORROWED' CHECK (status IN ('BORROWED', 'RETURNED')),
    FOREIGN KEY (book_id)   REFERENCES books(book_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE INDEX idx_books_title  ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_genre  ON books(genre);

CREATE INDEX idx_members_name  ON members(name);
CREATE INDEX idx_members_email ON members(email);

CREATE INDEX idx_borrow_book_id   ON borrow_records(book_id);
CREATE INDEX idx_borrow_member_id ON borrow_records(member_id);
CREATE INDEX idx_borrow_status    ON borrow_records(status);
CREATE INDEX idx_borrow_due_date  ON borrow_records(due_date);
CREATE INDEX idx_borrow_dates     ON borrow_records(borrow_date, due_date, return_date);

CREATE INDEX idx_librarians_username ON librarians(username);
