package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.*;

import java.util.Scanner;

public class Authentication {
    private static final String[] ROLES = {"ADMIN", "LIBRARIAN", "FACULTY", "STUDENT"};
    private static final String[] ROLE_LABELS = {
            "Admin / Chief Librarian",
            "Assistant Librarian / Library Staff",
            "Faculty / Teacher",
            "Student / Borrower"
    };

    private final UserDao userDao;
    private final BookDao bookDao;
    private final BorrowDao borrowDao;
    private final Scanner scanner;
    private final ActivityLogDao logDao = new ActivityLogDao(); // ActivityLogDao instance

    public Authentication(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner) {
        this.userDao = userDao;
        this.bookDao = bookDao;
        this.borrowDao = borrowDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n--- LIBRARY BORROWING SYSTEM ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            int choice = readInt("Choose: ");

            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User user = userDao.login(username, password);
        if (user == null) {
            System.out.println("Wrong username or password.");
            return;
        }

        // ---> ADD THIS: Log successful login <---
        logDao.logAction(user.id(), "USER_LOGIN",
                "User '" + user.username() + "' (ID: " + user.id() + ") logged in.");

        System.out.println("Welcome, " + user.username() + "! (" + user.roles() + ")");
        routeToMenu(user);

        // ---> ADD THIS: Log logout after user exits their role menu <---
        logDao.logAction(user.id(), "USER_LOGOUT",
                "User '" + user.username() + "' (ID: " + user.id() + ") logged out.");
        System.out.println("You have been logged out.");
    }

    private void routeToMenu(User user) {
        switch (user.roles().toUpperCase()) {
            case "ADMIN" -> new AdminMenu(userDao, bookDao, borrowDao, logDao, scanner, user).displayMenu();
            case "LIBRARIAN" -> new StaffMenu(userDao, bookDao, borrowDao, scanner, user).displayMenu();
            case "FACULTY" -> new FacultyMenu(userDao, bookDao, borrowDao, scanner, user).displayMenu();
            case "STUDENT", "USER" -> new StudentMenu(userDao, bookDao, borrowDao, scanner, user).displayMenu();
            default -> System.out.println("Unknown role: " + user.roles());
        }
    }

    private void register() {
        System.out.print("New username: ");
        String username = scanner.nextLine().trim();
        System.out.print("New password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        System.out.println("Select role:");
        for (int i = 0; i < ROLES.length; i++) {
            System.out.println((i + 1) + ". " + ROLE_LABELS[i]);
        }
        int roleChoice = readInt("Choose role: ");
        if (roleChoice < 1 || roleChoice > ROLES.length) {
            System.out.println("Invalid role.");
            return;
        }

        User newUser = new User(0, username, password, ROLES[roleChoice - 1], "PENDING");
        if (userDao.registerUser(newUser)) {
            System.out.println("Registered! Your account status is PENDING.");
        } else {
            System.out.println("Registration failed (username may already exist).");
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