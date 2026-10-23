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

    public AdminMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner) {
        this.userDao = userDao;
        this.bookDao = bookDao;
        this.borrowDao = borrowDao;
        this.scanner = scanner;
    }

    public void displayMenu() {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View all books");
            System.out.println("2. Add a book");
            System.out.println("3. Delete a book");
            System.out.println("4. View all borrow records");
            System.out.println("5. View all users");
            System.out.println("6. Approve user status");
            System.out.println("7. Logout");
            int choice = readInt("Choose: ");

            switch (choice) {
                case 1 -> showBooks();
                case 2 -> addBook();
                case 3 -> deleteBook();
                case 4 -> showAllRecords();
                case 5 -> showAllUsers();
                case 6 -> approveUserStatus();
                case 7 -> {
                    return;
                }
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
        int copies = readInt("Number of copies: ");

        if (title.isEmpty() || author.isEmpty() || copies < 0) {
            System.out.println("Invalid input.");
            return;
        }
        System.out.println(bookDao.addBook(title, author, isbn, copies)
                ? "Book added." : "Could not add the book.");
    }

    private void deleteBook() {
        showBooks();
        int id = readInt("Book ID to delete: ");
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
        for (User u : users) {
            System.out.println(u.id() + " | " + u.username() + " | Role: " + u.roles() + " | Status: " + u.status());
        }
    }

    private void approveUserStatus() {
        showAllUsers();
        int userId = readInt("Enter User ID to approve: ");

        // Assuming UserDao has a method like updateStatus(int userId, String status)
        // or approveUser(int userId)
        boolean success = userDao.updateUserStatus(userId, "APPROVED!");

        if (success) {
            System.out.println("User status successfully updated to APPROVED.");
        } else {
            System.out.println("Failed to update user status. Please check the User ID.");
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}