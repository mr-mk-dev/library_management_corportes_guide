package dao;

import model.BorrowRecord;
import database.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {

    private static final String BASE_SELECT =
            "SELECT br.*, b.title AS book_title, m.name AS member_name " +
            "FROM borrow_records br " +
            "JOIN books b ON br.book_id = b.book_id " +
            "JOIN members m ON br.member_id = m.member_id";

    public void issueBorrow(BorrowRecord record) throws SQLException {
        String sql = "INSERT INTO borrow_records (book_id, member_id, borrow_date, due_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getBookId());
            stmt.setInt(2, record.getMemberId());
            stmt.setDate(3, record.getBorrowDate());
            stmt.setDate(4, record.getDueDate());
            stmt.setString(5, record.getStatus());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    record.setRecordId(generatedKeys.getInt(1));
                }
            }
        }
    }

    public void returnBook(int recordId, Date returnDate, double fineAmount) throws SQLException {
        String sql = "UPDATE borrow_records SET return_date = ?, fine_amount = ?, status = 'RETURNED' WHERE record_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, returnDate);
            stmt.setDouble(2, fineAmount);
            stmt.setInt(3, recordId);
            stmt.executeUpdate();
        }
    }

    public List<BorrowRecord> getBorrowHistory() throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY br.borrow_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        }
        return records;
    }

    public List<BorrowRecord> getActiveBorrows() throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE br.status = 'BORROWED' ORDER BY br.borrow_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        }
        return records;
    }

    public List<BorrowRecord> getOverdueRecords(Date today) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE br.due_date < ? AND br.status = 'BORROWED' ORDER BY br.due_date ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, today);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSet(rs));
                }
            }
        }
        return records;
    }

    public List<BorrowRecord> getBorrowsByMember(int memberId) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE br.member_id = ? ORDER BY br.borrow_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSet(rs));
                }
            }
        }
        return records;
    }

    public List<BorrowRecord> getBorrowsByBook(int bookId) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE br.book_id = ? ORDER BY br.borrow_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSet(rs));
                }
            }
        }
        return records;
    }

    public BorrowRecord getRecordById(int recordId) throws SQLException {
        String sql = BASE_SELECT + " WHERE br.record_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, recordId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public boolean hasActiveBorrows(int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_records WHERE member_id = ? AND status = 'BORROWED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean hasActiveBookBorrows(int bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_records WHERE book_id = ? AND status = 'BORROWED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public double getTotalFineCollected() throws SQLException {
        String sql = "SELECT SUM(fine_amount) FROM borrow_records WHERE status = 'RETURNED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    public int getBorrowedBookCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_records WHERE status = 'BORROWED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private BorrowRecord mapResultSet(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(rs.getInt("record_id"));
        record.setBookId(rs.getInt("book_id"));
        record.setMemberId(rs.getInt("member_id"));
        record.setBorrowDate(rs.getDate("borrow_date"));
        record.setDueDate(rs.getDate("due_date"));
        record.setReturnDate(rs.getDate("return_date"));
        record.setFineAmount(rs.getDouble("fine_amount"));
        record.setStatus(rs.getString("status"));
        record.setBookTitle(rs.getString("book_title"));
        record.setMemberName(rs.getString("member_name"));
        return record;
    }
}
