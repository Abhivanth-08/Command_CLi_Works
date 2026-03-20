package model;

import java.time.LocalDate;

public class FineRecord {
    private String borrowerEmail;
    private String reason;
    private double amount;
    private LocalDate date;

    public FineRecord(String borrowerEmail, String reason, double amount, LocalDate date) {
        this.borrowerEmail = borrowerEmail;
        this.reason = reason;
        this.amount = amount;
        this.date = date;
    }

    public String getBorrowerEmail() {
        return borrowerEmail;
    }

    public String getReason() {
        return reason;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "[" + date + "] Reason: " + reason + ", Amount: Rs " + amount;
    }
}
