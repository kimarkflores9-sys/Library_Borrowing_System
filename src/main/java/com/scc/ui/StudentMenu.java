package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.User;

import java.util.Scanner;

public class StudentMenu extends BaseMenu {
    private final User user;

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
            System.out.println("3. My active loans");
            System.out.println("4. Logout");
            int choice = readInt("Choose: ");

            switch (choice) {
                case 1 -> showBooks();
                case 2 -> searchBooks();
                case 3 -> printRecords(borrowDao.getActiveByUser(user.id()));
                case 4 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}