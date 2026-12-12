package com.scc.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void initialize() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String createActivityLogsTable = "CREATE TABLE IF NOT EXISTS ActivityLogs (" +
                    "log_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "action_type TEXT NOT NULL, " +
                    "description TEXT NOT NULL, " +
                    "timestamp TEXT DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id));";

            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "role TEXT NOT NULL, " +
                    "status TEXT DEFAULT 'PENDING');";

            String createBooksTable = "CREATE TABLE IF NOT EXISTS books (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "author TEXT NOT NULL, " +
                    "isbn TEXT, " +
                    "available INTEGER NOT NULL DEFAULT 1);";

            String createBorrowTable = "CREATE TABLE IF NOT EXISTS borrow_records (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "book_id INTEGER NOT NULL, " +
                    "borrow_date TEXT NOT NULL, " +
                    "return_date TEXT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                    "FOREIGN KEY (book_id) REFERENCES books(id));";

            String createAdmin = "INSERT OR IGNORE INTO users (username, password, role, status) " +
                    "VALUES ('admin', 'admin123', 'ADMIN', 'APPROVED');";

            stmt.execute(createUsersTable);
            stmt.execute(createBooksTable);
            stmt.execute(createBorrowTable);
            stmt.execute(createActivityLogsTable);
            stmt.execute(createAdmin);
            // Older data used 'ACTIVE'; the system now uses 'APPROVED'
            stmt.execute("UPDATE users SET status = 'APPROVED' WHERE status = 'ACTIVE';");
            System.out.println("Database initialized successfully with foreign keys enabled.");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }
}