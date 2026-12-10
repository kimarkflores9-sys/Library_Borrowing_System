package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.BorrowRecord;
import com.scc.model.User;

import java.util.List;
import java.util.Scanner;

public class StudentMenu extends BaseMenu {
    private final User user;
    private final ActivityLogDao logDao = new ActivityLogDao();

    public StudentMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner, User user) {
        super(userDao, bookDao, borrowDao, scanner);
        this.user = user;
    }

    @Override
    public void displayMenu() {
        while (true) {
            System.out.println("\n--- STUDENT MENU ---");
            System.out.println("1. View books");
            System.out.println("2. Search books");
            System.out.println("3. Borrow a book");
            System.out.println("4. Return a book");
            System.out.println("5. My active loans");
            System.out.println("6. My borrowing history");
            System.out.println("7. Logout");
            int choice = readInt("Choose: ");

            switch (choice) {
                case 1 -> showBooks();
                case 2 -> searchBooks();
                case 3 -> borrowBook();
                case 4 -> returnBook();
                case 5 -> printRecords(borrowDao.getActiveByUser(user.id()));
                case 6 -> printRecords(borrowDao.getHistoryByUser(user.id()));
                case 7 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void borrowBook() {
        showBooks();
        int bookId = readInt("Book ID to borrow: ");
        if (bookId < 0) {
            System.out.println("Invalid book ID.");
            return;
        }
        if (borrowDao.borrowBook(user.id(), bookId)) {
            System.out.println("Book borrowed.");
            logDao.logAction(user.id(), "BOOK_BORROWED",
                    "User '" + user.username() + "' borrowed book ID " + bookId + ".");
        } else {
            System.out.println("Cannot borrow (not found or no copies available).");
        }
    }

    private void returnBook() {
        List<BorrowRecord> active = borrowDao.getActiveByUser(user.id());
        if (active.isEmpty()) {
            System.out.println("You have no books to return.");
            return;
        }
        printRecords(active);
        int recordId = readInt("Borrow record ID to return: ");

        // Make sure the record really belongs to this student
        boolean isMine = active.stream().anyMatch(r -> r.getId() == recordId);
        if (!isMine) {
            System.out.println("Cannot return (invalid record).");
            return;
        }
        if (borrowDao.returnBook(recordId)) {
            System.out.println("Book returned.");
            logDao.logAction(user.id(), "BOOK_RETURNED",
                    "User '" + user.username() + "' returned borrow record " + recordId + ".");
        } else {
            System.out.println("Cannot return (invalid record).");
        }
    }
}