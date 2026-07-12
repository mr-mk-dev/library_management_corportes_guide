package service;

import dao.LibrarianDAO;
import exception.AuthenticationException;
import exception.InvalidInputException;
import model.Librarian;
import util.InputValidator;
import util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private final LibrarianDAO librarianDAO;
    private Librarian currentUser;

    public AuthService() {
        this.librarianDAO = new LibrarianDAO();
        this.currentUser = null;
    }

    public void register(String username, String password, String fullName, String email)
            throws AuthenticationException, InvalidInputException, SQLException {

        if (!InputValidator.isNonEmpty(username)) {
            throw new InvalidInputException("Username cannot be empty.");
        }
        if (!InputValidator.isNonEmpty(password)) {
            throw new InvalidInputException("Password cannot be empty.");
        }
        if (!InputValidator.isNonEmpty(fullName)) {
            throw new InvalidInputException("Full name cannot be empty.");
        }
        if (!InputValidator.isNonEmpty(email)) {
            throw new InvalidInputException("Email cannot be empty.");
        }

        if (!InputValidator.isValidEmail(email)) {
            throw new InvalidInputException("Invalid email format: " + email);
        }

        if (librarianDAO.findByUsername(username) != null) {
            throw new AuthenticationException("Username '" + username + "' is already taken.");
        }

        if (librarianDAO.findByEmail(email) != null) {
            throw new AuthenticationException("Email '" + email + "' is already registered.");
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        Librarian librarian = new Librarian();
        librarian.setUsername(username);
        librarian.setPassword(hashedPassword);
        librarian.setFullName(fullName);
        librarian.setEmail(email);

        librarianDAO.register(librarian);
    }

    public Librarian login(String username, String password)
            throws AuthenticationException, SQLException {

        Librarian librarian = librarianDAO.findByUsername(username);

        if (librarian == null) {
            throw new AuthenticationException("Invalid username or password");
        }

        if (!PasswordUtil.verifyPassword(password, librarian.getPassword())) {
            throw new AuthenticationException("Invalid username or password");
        }

        this.currentUser = librarian;
        return librarian;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return this.currentUser != null;
    }

    public Librarian getCurrentUser() {
        return this.currentUser;
    }
}
