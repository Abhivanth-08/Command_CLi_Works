package model;

import java.util.*;

public class Cart {
    private List<Book> selectedBooks = new ArrayList<>();

    public void addBook(Book book) {
        selectedBooks.add(book);
    }

    public void removeBook(String isbn) {
        selectedBooks.removeIf(b -> b.getIsbn().equals(isbn));
    }

    public List<Book> getSelectedBooks() {
        return selectedBooks;
    }

    public void clear() {
        selectedBooks.clear();
    }
}
