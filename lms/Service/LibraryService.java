package Service;

import model.*;
import repository.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class LibraryService {
    private BookRepository bookRepository;
    private UserRepository userRepository;
    private Map<String, List<BorrowRecord>> activeBorrows = new HashMap<>();
    private final String BORROW_FILE = "borrows.txt";

    public LibraryService(BookRepository bookRepository, UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        loadBorrows();
    }

    public String checkout(Borrower borrower, Cart cart) {
        if (borrower.getSecurityDeposit() < 500) {
            return "Insufficient security deposit (Min Rs 500 required).";
        }

        List<Book> selected = cart.getSelectedBooks();
        if (selected.isEmpty()) return "Cart is empty.";
        
        int currentBorrowedCount = activeBorrows.getOrDefault(borrower.getEmail(), new ArrayList<>()).size();
        if (currentBorrowedCount + selected.size() > 3) {
            return "Cannot borrow more than 3 books in total.";
        }

        for (Book book : selected) {
            if (isAlreadyBorrowed(borrower, book.getIsbn())) {
                return "Cannot borrow same book twice: " + book.getName();
            }
            if (book.getQuantity() <= 0) {
                return "Book out of stock: " + book.getName();
            }
        }

        // Process checkout
        List<BorrowRecord> borrows = activeBorrows.computeIfAbsent(borrower.getEmail(), k -> new ArrayList<>());
        for (Book book : selected) {
            book.setQuantity(book.getQuantity() - 1);
            book.setBorrowCount(book.getBorrowCount() + 1);
            borrows.add(new BorrowRecord(borrower.getEmail(), book.getIsbn(), LocalDate.now(), LocalDate.now().plusDays(15), 0));
        }
        cart.clear();
        
        // Save book updates
        for (Book b : selected) bookRepository.addBook(b); 
        
        saveBorrows();
        return "Checkout successful!";
    }

    private boolean isAlreadyBorrowed(Borrower borrower, String isbn) {
        List<BorrowRecord> borrows = activeBorrows.get(borrower.getEmail());
        if (borrows == null) return false;
        return borrows.stream().anyMatch(r -> r.getIsbn().equals(isbn));
    }

    public String returnBook(Borrower borrower, String isbn, LocalDate actualReturnDate, boolean lost) {
        List<BorrowRecord> borrows = activeBorrows.get(borrower.getEmail());
        if (borrows == null) return "No active borrows.";

        BorrowRecord record = borrows.stream().filter(r -> r.getIsbn().equals(isbn)).findFirst().orElse(null);
        if (record == null) return "Book not borrowed by you.";

        Book book = bookRepository.getBookByIsbn(isbn);
        double fine = 0;

        if (lost) {
            fine = book.getPrice() * 0.5;
            addFine(borrower, "Lost book: " + book.getName(), fine);
        } else {
            long daysLate = ChronoUnit.DAYS.between(record.getReturnDate(), actualReturnDate);
            if (daysLate > 0) {
                fine = calculateFine(daysLate, book.getPrice());
                addFine(borrower, "Late return: " + book.getName() + " (" + daysLate + " days)", fine);
            }
            book.setQuantity(book.getQuantity() + 1);
            bookRepository.addBook(book); // Save book update
        }

        borrows.remove(record);
        saveBorrows();
        return "Book returned. Fine applied: Rs " + fine;
    }

    public String extendTenure(Borrower borrower, String isbn) {
        List<BorrowRecord> borrows = activeBorrows.get(borrower.getEmail());
        if (borrows == null) return "No active borrows.";

        BorrowRecord record = borrows.stream().filter(r -> r.getIsbn().equals(isbn)).findFirst().orElse(null);
        if (record == null) return "Book not borrowed by you.";

        if (record.getExtensionCount() >= 2) {
            return "Maximum extensions reached (2 times).";
        }

        record.setReturnDate(record.getReturnDate().plusDays(15));
        record.setExtensionCount(record.getExtensionCount() + 1);
        saveBorrows();
        return "Tenure extended by 15 days.";
    }

    public double calculateFine(long daysLate, double bookCost) {
        double totalFine = 0;
        if (daysLate <= 0) return 0;
        for (int i = 1; i <= daysLate; i++) {
            int period = (int)((i - 1) / 10);
            totalFine += 2.0 * Math.pow(2, period);
        }
        return Math.min(totalFine, bookCost * 0.8);
    }

    private void addFine(Borrower borrower, String reason, double amount) {
        if (amount > 0) {
            borrower.getFineHistory().add(new FineRecord(borrower.getEmail(), reason, amount, LocalDate.now()));
            borrower.setSecurityDeposit(borrower.getSecurityDeposit() - amount);
            userRepository.addUser(borrower); // Save borrower update
        }
    }

    public void reportLostCard(Borrower borrower) {
        borrower.setMembershipCardLost(true);
        addFine(borrower, "Lost membership card", 10.0);
    }

    private void loadBorrows() {
        File file = new File(BORROW_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    BorrowRecord r = new BorrowRecord(parts[0], parts[1], LocalDate.parse(parts[2]), LocalDate.parse(parts[3]), Integer.parseInt(parts[4]));
                    activeBorrows.computeIfAbsent(r.getBorrowerId(), k -> new ArrayList<>()).add(r);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load borrows: " + e.getMessage());
        }
    }

    private void saveBorrows() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BORROW_FILE))) {
            for (List<BorrowRecord> list : activeBorrows.values()) {
                for (BorrowRecord r : list) {
                    pw.println(r.getBorrowerId() + "," + r.getIsbn() + "," + r.getBorrowDate() + "," + r.getReturnDate() + "," + r.getExtensionCount());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not save borrows: " + e.getMessage());
        }
    }

    // Reports ... (rest remains same)
    public List<Book> getLowQuantityBooks() {
        return bookRepository.getAllBooks().stream().filter(b -> b.getQuantity() < 2).collect(Collectors.toList());
    }

    public List<Book> getNeverBorrowedBooks() {
        return bookRepository.getAllBooks().stream().filter(b -> b.getBorrowCount() == 0).collect(Collectors.toList());
    }

    public List<Book> getHeavilyBorrowedBooks() {
        return bookRepository.getAllBooks().stream()
                .filter(b -> b.getBorrowCount() > 5)
                .sorted((b1, b2) -> b2.getBorrowCount() - b1.getBorrowCount())
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getOutstandingBooksReport(LocalDate date) {
        List<Map<String, Object>> report = new ArrayList<>();
        activeBorrows.forEach((email, records) -> {
            for (BorrowRecord r : records) {
                if (r.getReturnDate().isBefore(date)) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("email", email);
                    map.put("isbn", r.getIsbn());
                    map.put("dueDate", r.getReturnDate());
                    report.add(map);
                }
            }
        });
        return report;
    }

    public String getBookStatus(String isbn) {
        Book book = bookRepository.getBookByIsbn(isbn);
        if (book == null) return "Book not found.";
        StringBuilder sb = new StringBuilder();
        sb.append("Book: ").append(book.getName()).append(" (").append(isbn).append(")\n");
        sb.append("Current Status: ");
        boolean found = false;
        for (Map.Entry<String, List<BorrowRecord>> entry : activeBorrows.entrySet()) {
            for (BorrowRecord r : entry.getValue()) {
                if (r.getIsbn().equals(isbn)) {
                    sb.append("Borrowed by ").append(entry.getKey()).append(", Expected Return: ").append(r.getReturnDate()).append("\n");
                    found = true;
                }
            }
        }
        if (!found) sb.append("Available in rack.\n");
        return sb.toString();
    }
    
    public List<BorrowRecord> getActiveBorrows(String email) {
        return activeBorrows.getOrDefault(email, new ArrayList<>());
    }
}
