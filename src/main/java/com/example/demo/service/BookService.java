package com.example.demo.service;

import com.example.demo.model.Book;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class BookService {
    private List<Book> books = new ArrayList<>();
    private Long nextId = 1L;

    public List<Book> getAllBooks() {
        return books;
    }

    public void addBook(Book book) {
        book.setId(nextId++);
        books.add(book);
    }

    public Optional<Book> getBookById(Long id) {
        return books.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public void updateBook(Book updatedBook) {
        Optional<Book> existing = getBookById(updatedBook.getId());
        if (existing.isPresent()) {
            Book b = existing.get();
            b.setTitle(updatedBook.getTitle());
            b.setAuthor(updatedBook.getAuthor());
        }
    }

    public void deleteBook(Long id) {
        books.removeIf(b -> b.getId().equals(id));
    }

    public boolean existsByTitleAndAuthor(String title, String author) {
        return books.stream().anyMatch(b ->
                b.getTitle().equalsIgnoreCase(title.trim()) &&
                b.getAuthor().equalsIgnoreCase(author.trim())
        );
    }
    
}

