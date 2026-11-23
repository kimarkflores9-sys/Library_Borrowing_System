package com.scc.ui;

import com.scc.dao.*;

import java.util.Scanner;

public class StaffMenu extends BaseMenu {

    public StaffMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner) {
        super(userDao, bookDao, borrowDao, scanner);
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
        System.out.println(bookDao.addBook(title, author, isbn, copies)
                ? "Book added." : "Could not add the book.");
    }

    private void checkout() {
        showBooks();
        int userId = readInt("Borrower's user ID: ");
        int bookId = readInt("Book ID: ");
        System.out.println(borrowDao.borrowBook(userId, bookId)
                ? "Checked out." : "Cannot check out (invalid user or book, or no copies left).");
    }

    private void processReturn() {
        printRecords(borrowDao.getAllRecords());
        int recordId = readInt("Borrow record ID to return: ");
        System.out.println(borrowDao.returnBook(recordId)
                ? "Book returned." : "Cannot return (invalid record or already returned).");
    }
}