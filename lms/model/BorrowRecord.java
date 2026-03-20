package model;

import java.time.LocalDate;

public class BorrowRecord {

    private String borrowerId;
    private String isbn;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private int extensionCount;

    public BorrowRecord() {}

    public BorrowRecord(String borrowerId, String isbn, LocalDate borrowDate, LocalDate returnDate, int extensionCount) {
        this.borrowerId = borrowerId;
        this.isbn = isbn;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.extensionCount = extensionCount;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    public void setBorrowerId(String borrowerId) {
        this.borrowerId = borrowerId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public int getExtensionCount() {
        return extensionCount;
    }

    public void setExtensionCount(int extensionCount) {
        this.extensionCount = extensionCount;
    }

}