package com.scc.dao;

import com.scc.model.BorrowRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowDao {

    private BorrowRecord map(ResultSet rs) throws SQLException {
        return new BorrowRecord(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("book_id"),
                rs.getString("borrow_date"),
                rs.getString("return_date")
        );
    }

    /** Borrow a book: only works if copies are available. */
    public boolean borrowBook(int userId, int bookId) {
        String check = "SELECT available FROM books WHERE id = ?";
        String insert = "INSERT INTO borrow_records (user_id, book_id, borrow_date) VALUES (?, ?, date('now'))";
        String update = "UPDATE books SET available = available - 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement c = conn.prepareStatement(check)) {
                c.setInt(1, bookId);
                try (ResultSet rs = c.executeQuery()) {
                    if (!rs.next() || rs.getInt("available") <= 0) {
                        conn.rollback();
                        return false;
                    }
                }
                try (PreparedStatement i = conn.prepareStatement(insert);
                     PreparedStatement u = conn.prepareStatement(update)) {
                    i.setInt(1, userId);
                    i.setInt(2, bookId);
                    i.executeUpdate();
                    u.setInt(1, bookId);
                    u.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error borrowing book: " + e.getMessage());
            return false;
        }
    }

    /** Return a book using the borrow record id. */
    public boolean returnBook(int recordId) {
        String find = "SELECT book_id FROM borrow_records WHERE id = ? AND return_date IS NULL";
        String mark = "UPDATE borrow_records SET return_date = date('now') WHERE id = ?";
        String update = "UPDATE books SET available = available + 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement f = conn.prepareStatement(find)) {
                f.setInt(1, recordId);
                int bookId;
                try (ResultSet rs = f.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    bookId = rs.getInt("book_id");
                }
                try (PreparedStatement m = conn.prepareStatement(mark);
                     PreparedStatement u = conn.prepareStatement(update)) {
                    m.setInt(1, recordId);
                    m.executeUpdate();
                    u.setInt(1, bookId);
                    u.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
            return false;
        }
    }

    /** Books a user has borrowed and not yet returned. */
    public List<BorrowRecord> getActiveByUser(int userId) {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records WHERE user_id = ? AND return_date IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading records: " + e.getMessage());
        }
        return list;
    }

    /** Full borrowing history of one user (returned and not returned). */
    public List<BorrowRecord> getHistoryByUser(int userId) {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records WHERE user_id = ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading history: " + e.getMessage());
        }
        return list;
    }

    /** All borrow records (for the admin and staff). */
    public List<BorrowRecord> getAllRecords() {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.out.println("Error loading records: " + e.getMessage());
        }
        return list;
    }
}