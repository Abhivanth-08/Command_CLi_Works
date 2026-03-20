import model.*;
import repository.*;
import Service.*;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static UserRepository userRepository = new UserRepository();
    private static BookRepository bookRepository = new BookRepository();
    private static AuthService authService = new AuthService(userRepository);
    private static LibraryService libraryService = new LibraryService(bookRepository, userRepository);
    private static Cart currentCart = new Cart();
    private static User currentUser = null;

    public static void main(String[] args) {
        while (true) {
            if (currentUser == null) {
                showLoginMenu();
            } else if (currentUser instanceof Admin) {
                showAdminMenu();
            } else if (currentUser instanceof Borrower) {
                showBorrowerMenu();
            }
        }
    }

    private static void showLoginMenu() {
        System.out.println("\n--- Library Management System ---");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Select choice: ");
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            currentUser = authService.login(email, password);
            if (currentUser == null) {
                System.out.println("Invalid credentials!");
            } else {
                System.out.println("Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")");
            }
        } else if (choice.equals("2")) {
            System.exit(0);
        }
    }

    private static void showAdminMenu() {
        Admin admin = (Admin) currentUser;
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. Add Book");
        System.out.println("2. Modify Book Quantity");
        System.out.println("3. Delete Book");
        System.out.println("4. Add User (Admin/Borrower)");
        System.out.println("5. View All Books");
        System.out.println("6. Search Book");
        System.out.println("7. Manage Borrower Fine Limit");
        System.out.println("8. View Reports");
        System.out.println("9. Logout");
        System.out.print("Choice: ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1": addBook(); break;
            case "2": modifyBook(); break;
            case "3": deleteBook(); break;
            case "4": addUser(); break;
            case "5": viewBooks(); break;
            case "6": searchBook(); break;
            case "7": manageFineLimit(); break;
            case "8": viewReports(); break;
            case "9": currentUser = null; break;
            default: System.out.println("Invalid choice.");
        }
    }

    private static void showBorrowerMenu() {
        Borrower borrower = (Borrower) currentUser;
        System.out.println("\n--- Borrower Menu ---");
        System.out.println("1. View Available Books");
        System.out.println("2. Add Book to Cart");
        System.out.println("3. Remove Book from Cart");
        System.out.println("4. View Cart & Checkout");
        System.out.println("5. Return Book");
        System.out.println("6. Extend Tenure");
        System.out.println("7. Mark Book Lost");
        System.out.println("8. Inform Card Lost");
        System.out.println("9. View Previous Fines");
        System.out.println("10. View Active Borrows");
        System.out.println("11. Logout");
        System.out.print("Choice: ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1": viewBooks(); break;
            case "2": addToCart(); break;
            case "3": removeFromCart(); break;
            case "4": checkout(); break;
            case "5": returnBook(false); break;
            case "6": extendTenure(); break;
            case "7": returnBook(true); break;
            case "8": libraryService.reportLostCard(borrower); System.out.println("Card reported lost. Fine applied."); break;
            case "9": viewFines(borrower); break;
            case "10": viewActiveBorrows(borrower); break;
            case "11": currentUser = null; currentCart.clear(); break;
            default: System.out.println("Invalid choice.");
        }
    }

    // Admin Actions
    private static void addBook() {
        System.out.print("ISBN: "); String isbn = scanner.nextLine();
        System.out.print("Name: "); String name = scanner.nextLine();
        System.out.print("Author: "); String author = scanner.nextLine();
        System.out.print("Price: "); double price = Double.parseDouble(scanner.nextLine());
        System.out.print("Quantity: "); int q = Integer.parseInt(scanner.nextLine());
        bookRepository.addBook(new Book(isbn, name, author, price, q));
        System.out.println("Book added.");
    }

    private static void modifyBook() {
        System.out.print("ISBN to modify: "); String isbn = scanner.nextLine();
        Book book = bookRepository.getBookByIsbn(isbn);
        if (book != null) {
            System.out.print("New Quantity: ");
            book.setQuantity(Integer.parseInt(scanner.nextLine()));
            System.out.println("Updated.");
        } else System.out.println("Not found.");
    }

    private static void deleteBook() {
        System.out.print("ISBN to delete: "); String isbn = scanner.nextLine();
        bookRepository.deleteBook(isbn);
        System.out.println("Deleted.");
    }

    private static void addUser() {
        System.out.print("Type (1: Admin, 2: Borrower): "); String type = scanner.nextLine();
        System.out.print("Email: "); String email = scanner.nextLine();
        System.out.print("Password: "); String pwd = scanner.nextLine();
        System.out.print("Name: "); String name = scanner.nextLine();
        if (type.equals("1")) userRepository.addUser(new Admin(email, pwd, name));
        else userRepository.addUser(new Borrower(email, pwd, name));
        System.out.println("User added.");
    }

    private static void viewBooks() {
        System.out.println("Sort by (1: Name, 2: Quantity): ");
        String sort = scanner.nextLine();
        List<Book> books = bookRepository.getAllBooks();
        if (sort.equals("1")) books.sort(Comparator.comparing(Book::getName));
        else books.sort(Comparator.comparing(Book::getQuantity));
        books.forEach(System.out::println);
    }

    private static void searchBook() {
        System.out.print("Search by (1: ISBN, 2: Name): ");
        String type = scanner.nextLine();
        if (type.equals("1")) {
            System.out.print("ISBN: "); String isbn = scanner.nextLine();
            System.out.println(bookRepository.getBookByIsbn(isbn));
        } else {
            System.out.print("Name: "); String name = scanner.nextLine();
            bookRepository.searchByName(name).forEach(System.out::println);
        }
    }

    private static void manageFineLimit() {
        System.out.print("Borrower Email: "); String email = scanner.nextLine();
        User user = userRepository.getUserByEmail(email);
        if (user instanceof Borrower) {
            System.out.print("New Fine Limit: ");
            ((Borrower) user).setFineLimit(Double.parseDouble(scanner.nextLine()));
            System.out.println("Limit updated.");
        } else System.out.println("Borrower not found.");
    }

    private static void viewReports() {
        System.out.println("\n--- Reports ---");
        System.out.println("1. Refill needed (Low Quantity)");
        System.out.println("2. Never borrowed books");
        System.out.println("3. Heavily borrowed books");
        System.out.println("4. Outstanding returns on a date");
        System.out.println("5. Check status by ISBN");
        String choice = scanner.nextLine();
        switch (choice) {
            case "1": libraryService.getLowQuantityBooks().forEach(System.out::println); break;
            case "2": libraryService.getNeverBorrowedBooks().forEach(System.out::println); break;
            case "3": libraryService.getHeavilyBorrowedBooks().forEach(System.out::println); break;
            case "4": 
                System.out.print("Enter Date (DD/MM/YYYY): ");
                LocalDate date = LocalDate.parse(scanner.nextLine(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                libraryService.getOutstandingBooksReport(date).forEach(System.out::println);
                break;
            case "5":
                System.out.print("ISBN: ");
                System.out.println(libraryService.getBookStatus(scanner.nextLine()));
                break;
        }
    }

    // Borrower Actions
    private static void addToCart() {
        System.out.print("ISBN to add: "); String isbn = scanner.nextLine();
        Book book = bookRepository.getBookByIsbn(isbn);
        if (book != null) {
            currentCart.addBook(book);
            System.out.println("Added to cart.");
        } else System.out.println("Not found.");
    }

    private static void removeFromCart() {
        System.out.print("ISBN to remove: "); String isbn = scanner.nextLine();
        currentCart.removeBook(isbn);
        System.out.println("Removed.");
    }

    private static void checkout() {
        System.out.println("Cart: " + currentCart.getSelectedBooks());
        String res = libraryService.checkout((Borrower) currentUser, currentCart);
        System.out.println(res);
    }

    private static void returnBook(boolean lost) {
        System.out.print("ISBN to return: "); String isbn = scanner.nextLine();
        System.out.print("Today's Date (DD/MM/YYYY): ");
        LocalDate date = LocalDate.parse(scanner.nextLine(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String res = libraryService.returnBook((Borrower) currentUser, isbn, date, lost);
        System.out.println(res);
    }

    private static void extendTenure() {
        System.out.print("ISBN to extend: "); String isbn = scanner.nextLine();
        String res = libraryService.extendTenure((Borrower) currentUser, isbn);
        System.out.println(res);
    }

    private static void viewFines(Borrower b) {
        b.getFineHistory().forEach(System.out::println);
        System.out.println("Current Security Deposit: Rs " + b.getSecurityDeposit());
    }

    private static void viewActiveBorrows(Borrower b) {
        libraryService.getActiveBorrows(b.getEmail()).forEach(r -> {
            System.out.println("ISBN: " + r.getIsbn() + " | Due: " + r.getReturnDate() + " | Extensions: " + r.getExtensionCount());
        });
    }
}