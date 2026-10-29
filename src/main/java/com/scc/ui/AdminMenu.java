package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.*;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final UserDao userDao;
    private final BookDao bookDao;
    private final BorrowDao borrowDao;
    private final Scanner scanner;
    private final User currentAdmin;

    public AdminMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao,
                     Scanner scanner, User currentAdmin) {
        this.userDao = userDao;
        this.bookDao = bookDao;
        this.borrowDao = borrowDao;
        this.scanner = scanner;
        this.currentAdmin = currentAdmin;   // FIXED: was self-assigned (null)
    }

    public void displayMenu() {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View all books");
            System.out.println("2. Add a book");
            System.out.println("3. Delete a book");
            System.out.println("4. View all borrow records");
            System.out.println("5. View all users");
            System.out.println("6. Update user role and status");
            System.out.println("7. Logout");
            int choice = readIntInput("Choose: ");

            switch (choice) {
                case 1 -> showBooks();
                case 2 -> addBook();
                case 3 -> deleteBook();
                case 4 -> showAllRecords();
                case 5 -> showAllUsers();
                case 6 -> updateUserRoleAndStatus();
                case 7 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void showBooks() {
        List<Book> books = bookDao.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books yet.");
            return;
        }
        for (Book b : books) {
            System.out.println(b.id() + " | " + b.title() + " | " + b.author()
                    + " | " + b.isbn() + " | available: " + b.available());
        }
    }

    private void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        int copies = readIntInput("Number of copies: ");

        if (title.isEmpty() || author.isEmpty() || copies < 0) {
            System.out.println("Invalid input.");
            return;
        }
        System.out.println(bookDao.addBook(title, author, isbn, copies)
                ? "Book added." : "Could not add the book.");
    }

    private void deleteBook() {
        showBooks();
        int id = readIntInput("Book ID to delete: ");
        System.out.println(bookDao.deleteBook(id)
                ? "Book deleted." : "Could not delete (invalid ID or the book has borrow records).");
    }

    private void showAllRecords() {
        List<BorrowRecord> records = borrowDao.getAllRecords();
        if (records.isEmpty()) {
            System.out.println("No borrow records yet.");
            return;
        }
        for (BorrowRecord r : records) {
            String returned = (r.getReturnDate() == null) ? "not returned" : r.getReturnDate().toString();
            System.out.println("Record " + r.getId() + " | User " + r.getUserId()
                    + " | Book " + r.getBookId() + " | borrowed " + r.getBorrowDate()
                    + " | returned: " + returned);
        }
    }

    private void showAllUsers() {
        List<User> users = userDao.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        System.out.println("\n+-----+----------------------+---------------+------------+");
        System.out.printf("| %-3s | %-20s | %-13s | %-10s |%n", "ID", "Username", "Role", "Status");
        System.out.println("+-----+----------------------+---------------+------------+");
        for (User u : users) {
            System.out.printf("| %-3d | %-20s | %-13s | %-10s |%n",
                    u.id(), u.username(), u.roles(), u.status());
        }
        System.out.println("+-----+----------------------+---------------+------------+");
    }

    private void updateUserRoleAndStatus() {
        showAllUsers();
        int targetUserId = readIntInput("Enter User ID to update (0 to cancel): ");
        if (targetUserId == 0) {
            System.out.println("Update cancelled.");
            return;
        }
        if (targetUserId == currentAdmin.id()) {
            System.out.println("WARNING: Modifying the currently active admin account is restricted.");
            return;
        }

        String newRole = readValidRole();
        if (newRole == null) { System.out.println("Update cancelled."); return; }

        String newStatus = readValidStatus();
        if (newStatus == null) { System.out.println("Update cancelled."); return; }

        boolean success = userDao.updateUserRoleAndStatus(targetUserId, newRole, newStatus);
        System.out.println(success
                ? "SUCCESS: User " + targetUserId + " updated to role " + newRole
                + " and status " + newStatus + "."
                : "Failed to update user. Please check the User ID.");
    }

    // ---------- Input validation wrappers ----------

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number (digits only).");
            }
        }
    }

    // Returns null if the admin enters 0 to cancel
    // Returns null if the admin enters 0 to cancel
    private String readValidRole() {
        while (true) {
            System.out.print("Enter new role (LIBRARY STAFF, BORROWER, TEACHER, ADMIN) or 0 to cancel: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("0")) return null;
            if (input.equals("LIBRARY STAFF") || input.equals("BORROWER")
                    || input.equals("TEACHER") || input.equals("ADMIN")) {
                return input;
            }
            System.out.println("Invalid role. Valid roles: LIBRARY STAFF, BORROWER, TEACHER, ADMIN.");
        }
    }

    // Returns null if the admin enters 0 to cancel
    private String readValidStatus() {
        while (true) {
            System.out.print("Enter new status (APPROVED, PENDING) or 0 to cancel: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("0")) return null;
            if (input.equals("APPROVED") || input.equals("PENDING")) return input;
            System.out.println("Invalid status. Valid statuses: APPROVED, PENDING.");
        }
    }
}