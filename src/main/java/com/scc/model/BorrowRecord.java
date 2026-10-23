package com.scc.model;

public class BorrowRecord {
    private final int id;
    private final int userId;
    private final int bookId;
    private final String borrowDate;
    private final String returnDate; // null if not yet returned

    public BorrowRecord(int id, int userId, int bookId, String borrowDate, String returnDate) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getBookId() { return bookId; }
    public String getBorrowDate() { return borrowDate; }
    public String getReturnDate() { return returnDate; }
}