package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.*;

import java.util.List;
import java.util.Scanner;

public abstract class BaseMenu {
    protected final UserDao userDao;
    protected final BookDao bookDao;
    protected final BorrowDao borrowDao;
    protected final Scanner scanner;
    protected final ActivityLogDao logDao = new ActivityLogDao();

    protected BaseMenu(UserDao userDao, BookDao bookDao, BorrowDao borrowDao, Scanner scanner) {
        this.userDao = userDao;
        this.bookDao = bookDao;
        this.borrowDao = borrowDao;
        this.scanner = scanner;
    }

    public abstract void displayMenu();

    protected void showBooks() {
        printBooks(bookDao.getAllBooks());
    }

    protected void searchBooks() {
        System.out.print("Search (title, author or ISBN): ");
        String keyword = scanner.nextLine().trim();
        printBooks(bookDao.searchBooks(keyword));
    }

    protected void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        for (Book b : books) {
            System.out.println(b.id() + " | " + b.title() + " | " + b.author()
                    + " | " + b.isbn() + " | available: " + b.available());
        }
    }

    protected void printRecords(List<BorrowRecord> records) {
        if (records.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (BorrowRecord r : records) {
            String returned = (r.getReturnDate() == null) ? "not returned" : r.getReturnDate().toString();
            System.out.println("Record " + r.getId() + " | User " + r.getUserId()
                    + " | Book " + r.getBookId() + " | borrowed " + r.getBorrowDate()
                    + " | returned: " + returned);
        }
    }

    protected int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}