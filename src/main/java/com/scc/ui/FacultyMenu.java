package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.User;

import java.util.Scanner;

public class FacultyMenu extends BaseMenu {
    private final User user;

    public FacultyMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner, User user) {
        super(userDao, bookDao, borrowDao, scanner);
        this.user = user;
    }

    @Override
    public void displayMenu() {
        while (true) {
            System.out.println("\n--- FACULTY MENU ---");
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
                case 3 -> {
                    showBooks();
                    int bookId = readInt("Book ID to borrow: ");
                    System.out.println(borrowDao.borrowBook(user.id(), bookId)
                            ? "Book borrowed." : "Cannot borrow (not found or no copies available).");
                }
                case 4 -> {
                    printRecords(borrowDao.getActiveByUser(user.id()));
                    int recordId = readInt("Borrow record ID to return: ");
                    System.out.println(borrowDao.returnBook(recordId)
                            ? "Book returned." : "Cannot return (invalid record).");
                }
                case 5 -> printRecords(borrowDao.getActiveByUser(user.id()));
                case 6 -> printRecords(borrowDao.getHistoryByUser(user.id()));
                case 7 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}