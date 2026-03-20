package repository;

import model.Book;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class BookRepository {
    private Map<String, Book> books = new LinkedHashMap<>();
    private final String FILE_NAME = "books.txt";

    public BookRepository() {
        loadFromFile();
    }

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
        saveToFile();
    }

    public Book getBookByIsbn(String isbn) {
        return books.get(isbn);
    }

    public void deleteBook(String isbn) {
        books.remove(isbn);
        saveToFile();
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public List<Book> searchByName(String name) {
        return books.values().stream()
                .filter(b -> b.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    private void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    Book b = new Book(parts[0], parts[1], parts[2], Double.parseDouble(parts[3]), Integer.parseInt(parts[4]));
                    if (parts.length > 5) b.setBorrowCount(Integer.parseInt(parts[5]));
                    books.put(b.getIsbn(), b);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load books: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Book b : books.values()) {
                pw.println(b.getIsbn() + "," + b.getName() + "," + b.getAuthor() + "," + b.getPrice() + "," + b.getQuantity() + "," + b.getBorrowCount());
            }
        } catch (IOException e) {
            System.err.println("Could not save books: " + e.getMessage());
        }
    }
}
