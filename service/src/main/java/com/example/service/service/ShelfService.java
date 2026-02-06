package com.example.service.service;

import com.example.service.entity.Book;
import com.example.service.entity.BookShelf;
import com.example.service.entity.User;
import com.example.service.repository.BookRepository;
import com.example.service.repository.BookShelfRepository;
import com.example.service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ShelfService {

    @Autowired
    private BookShelfRepository shelfRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    public BookShelf createShelf(String username, String name, String description) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("Пользователь не найден");
        }

        BookShelf shelf = new BookShelf(name, description, userOpt.get());
        return shelfRepository.save(shelf);
    }

    public List<BookShelf> getUserShelves(String username) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("Пользователь не найден");
        }

        return shelfRepository.findByUserId(userOpt.get().getId());
    }

    public BookShelf getShelfWithBooks(Long shelfId, String username) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("Пользователь не найден");
        }

        Optional<BookShelf> shelfOpt = shelfRepository.findById(shelfId);
        if (!shelfOpt.isPresent()) {
            throw new RuntimeException("Полка не найдена");
        }

        BookShelf shelf = shelfOpt.get();
        if (!shelf.getUser().getId().equals(userOpt.get().getId())) {
            throw new RuntimeException("Доступ запрещен");
        }

        shelf.getBooks().size();
        return shelf;
    }

    @Transactional
    public void addBookToShelf(Long shelfId, Long bookId, String username) {
        BookShelf shelf = validateShelfAccess(shelfId, username);
        Optional<Book> bookOpt = bookRepository.findById(bookId);

        if (!bookOpt.isPresent()) {
            throw new RuntimeException("Книга не найдена");
        }

        Book book = bookOpt.get();
        if (shelf.containsBook(book)) {
            throw new RuntimeException("Книга уже на этой полке");
        }

        shelf.addBook(book);
        shelfRepository.save(shelf);
    }

    @Transactional
    public void removeBookFromShelf(Long shelfId, Long bookId, String username) {
        BookShelf shelf = validateShelfAccess(shelfId, username);
        Optional<Book> bookOpt = bookRepository.findById(bookId);

        if (!bookOpt.isPresent()) {
            throw new RuntimeException("Книга не найдена");
        }

        Book book = bookOpt.get();
        if (!shelf.containsBook(book)) {
            throw new RuntimeException("Книга не на этой полке");
        }

        shelf.removeBook(book);
        shelfRepository.save(shelf);
    }

    @Transactional
    public void moveBookToShelf(Long bookId, Long fromShelfId, Long toShelfId, String username) {
        removeBookFromShelf(fromShelfId, bookId, username);

        addBookToShelf(toShelfId, bookId, username);
    }

    @Transactional
    public void deleteShelf(Long shelfId, String username) {
        BookShelf shelf = validateShelfAccess(shelfId, username);
        shelfRepository.delete(shelf);
    }

    private BookShelf validateShelfAccess(Long shelfId, String username) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("Пользователь не найден");
        }

        Optional<BookShelf> shelfOpt = shelfRepository.findById(shelfId);
        if (!shelfOpt.isPresent()) {
            throw new RuntimeException("Полка не найдена");
        }

        BookShelf shelf = shelfOpt.get();
        if (!shelf.getUser().getId().equals(userOpt.get().getId())) {
            throw new RuntimeException("Доступ запрещен");
        }

        return shelf;
    }
}
