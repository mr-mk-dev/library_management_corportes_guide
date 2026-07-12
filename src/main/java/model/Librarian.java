package model;

import java.sql.Timestamp;

public class Librarian {

    private int librarianId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private Timestamp createdAt;

    public Librarian() {
    }

    public Librarian(String username, String password, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
    }

    public Librarian(int librarianId, String username, String password,
                     String fullName, String email, Timestamp createdAt) {
        this.librarianId = librarianId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.createdAt = createdAt;
    }

    public int getLibrarianId() { return librarianId; }
    public void setLibrarianId(int librarianId) { this.librarianId = librarianId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format(
            "Librarian[ID=%d | Username='%s' | Name='%s' | Email='%s' | Created=%s]",
            librarianId, username, fullName, email,
            createdAt != null ? createdAt.toString() : "N/A"
        );
    }
}
