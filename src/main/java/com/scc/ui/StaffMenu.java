package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.User;

import java.util.Scanner;

public class StaffMenu extends BaseMenu {
    private final User user;

    public StaffMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner, User user) {
        super(userDao, bookDao, borrowDao, scanner);
        this.user = user;
    }

    @Override
    public void displayMenu() {
        while (true) {
            System.out.println("\n--- LIBRARY STAFF MENU ---");
            System.out.println("1. View books");
            System.out.println("2. Search books");
            System.out.println("3. Add book to inventory");
            System.out.println("4. Check out a book for a user");
            System.out.println("5. Process a return");
            System.out.println("6. View all borrow records");
            System.out.println("7. Logout");
            int choice = readInt("Choose: ");

            switch (choice) {
                case 1 -> showBooks();
                case 2 -> searchBooks();
                case 3 -> addBook();
                case 4 -> checkout();
                case 5 -> processReturn();
                case 6 -> printRecords(borrowDao.getAllRecords());
                case 7 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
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
        boolean added = bookDao.addBook(title, author, isbn, copies);
        if (added) {
            logDao.logAction(user.id(), "BOOK_ADDED",
                    "Staff [" + user.id() + "] added book '" + title + "'");
        }
        System.out.println(added ? "Book added." : "Could not add the book.");
    }

    private void checkout() {
        showBooks();
        int userId = readInt("Borrower's user ID: ");
        int bookId = readInt("Book ID: ");
        if (borrowDao.borrowBook(userId, bookId)) {
            System.out.println("Checked out.");
            logDao.logAction(user.id(), "BOOK_BORROWED",
                    "Staff [" + user.id() + "] checked out book ID " + bookId + " for User " + userId + ".");
        } else {
            System.out.println("Cannot check out (invalid user or book, or no copies left).");
        }
    }

    private void processReturn() {
        printRecords(borrowDao.getAllRecords());
        int recordId = readInt("Borrow record ID to return: ");
        if (borrowDao.returnBook(recordId)) {
            System.out.println("Book returned.");
            logDao.logAction(user.id(), "BOOK_RETURNED",
                    "Staff [" + user.id() + "] processed return of borrow record " + recordId + ".");
        } else {
            System.out.println("Cannot return (invalid record or already returned).");
        }
    }
}