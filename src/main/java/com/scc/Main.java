package com.scc;

import com.scc.dao.BookDao;
import com.scc.dao.BorrowDao;
import com.scc.dao.DatabaseInitializer;
import com.scc.dao.UserDao;
import com.scc.ui.Authentication;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize database and enable foreign key constraints
        DatabaseInitializer.initialize();

        // 2. Create the DAOs and the scanner
        UserDao userDao = new UserDao();
        BookDao bookDao = new BookDao();
        BorrowDao borrowDao = new BorrowDao();
        Scanner scanner = new Scanner(System.in);

        // 3. Hand over to the Authentication UI
        Authentication auth = new Authentication(userDao, bookDao, borrowDao, scanner);
        auth.start();
    }
}