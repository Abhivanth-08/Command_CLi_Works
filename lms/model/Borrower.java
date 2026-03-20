package model;

import java.util.*;

public class Borrower extends User {

    private double securityDeposit = 1500.0;
    private List<String> borrowedBooks;
    private boolean membershipCardLost = false;
    private double fineLimit = 500.0; // Default limit
    private List<FineRecord> fineHistory = new ArrayList<>();

    public Borrower() {
        this.role = "BORROWER";
        this.borrowedBooks = new ArrayList<>();
    }

    public Borrower(String email , String password, String name) {
        super(email, password, name, "BORROWER");
        this.securityDeposit = 1500.0;
        this.borrowedBooks = new ArrayList<>();
    }

    public double getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public List<String> getBorrowedBooks() {
        return borrowedBooks;
    }

    public void setBorrowedBooks(List<String> borrowedBooks) {
        this.borrowedBooks = borrowedBooks;
    }

    public boolean isMembershipCardLost() {
        return membershipCardLost;
    }

    public void setMembershipCardLost(boolean membershipCardLost) {
        this.membershipCardLost = membershipCardLost;
    }

    public double getFineLimit() {
        return fineLimit;
    }

    public void setFineLimit(double fineLimit) {
        this.fineLimit = fineLimit;
    }

    public List<FineRecord> getFineHistory() {
        return fineHistory;
    }

    @Override
    public String toString() {
        return "Borrower{" +
                "email='" + email + '\'' +
                ", name='" + name + '\'' +
                ", role='" + role + '\'' +
                ", securityDeposit=" + securityDeposit +
                ", borrowedBooks=" + borrowedBooks +
                ", cardLost=" + membershipCardLost +
                ", fineLimit=" + fineLimit +
                '}';
    }   
}

