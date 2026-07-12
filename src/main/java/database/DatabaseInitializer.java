package database;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private static final String SERVER_URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/library";
    private static final String USERNAME = "manish";
    private static final String PASSWORD = "Manish7200";
    private static final String SCHEMA_PATH = "SQL/schema.sql";

    public static void initialize() {
        System.out.println("Checking database configuration...");
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found.");
            return;
        }

        try {
            ensureDatabaseExists();
        } catch (SQLException e) {
            System.err.println("Failed to verify/create database: " + e.getMessage());
            return;
        }

        try {
            ensureTablesExist();
        } catch (SQLException | IOException e) {
            System.err.println("Failed to verify/initialize database schema: " + e.getMessage());
        }
    }

    private static void ensureDatabaseExists() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD)) {
            System.out.println("Database 'library' exists.");
            return;
        } catch (SQLException e) {
            if ("3D000".equals(e.getSQLState()) || e.getMessage().contains("does not exist")) {
                System.out.println("Database 'library' not found. Creating it...");
                try (Connection conn = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
                     Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("CREATE DATABASE library");
                    System.out.println("Database 'library' created successfully.");
                } catch (SQLException createEx) {
                    throw new SQLException("Database 'library' does not exist and could not be created: " + createEx.getMessage(), createEx);
                }
            } else {
                throw e;
            }
        }
    }

    private static void ensureTablesExist() throws SQLException, IOException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             Statement stmt = conn.createStatement()) {

            String[] requiredTables = {"librarians", "books", "members", "borrow_records"};
            boolean schemaMissing = false;

            for (String table : requiredTables) {
                ResultSet rs = stmt.executeQuery(
                    "SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = '" + table + "'"
                );
                boolean exists = rs.next();
                rs.close();

                if (!exists) {
                    schemaMissing = true;
                    System.out.println("Table '" + table + "' is missing.");
                }
            }

            if (schemaMissing) {
                System.out.println("Table structure missing or incomplete. Initializing schema from " + SCHEMA_PATH + "...");
                executeSchemaFile(stmt);
                System.out.println("Database schema initialized successfully.");
            } else {
                System.out.println("Database tables verified.");
            }
        }
    }

    private static void executeSchemaFile(Statement stmt) throws IOException, SQLException {
        File schemaFile = new File(SCHEMA_PATH);
        if (!schemaFile.exists()) {
            throw new IOException("Schema file not found at: " + schemaFile.getAbsolutePath());
        }

        String sqlContent = Files.readString(Path.of(SCHEMA_PATH));
        String[] queries = sqlContent.split(";");
        for (String query : queries) {
            String trimmedQuery = query.trim();
            if (!trimmedQuery.isEmpty()) {
                stmt.execute(trimmedQuery);
            }
        }
    }
}
