package com.example.service.service;

import com.example.service.entity.Book;
import com.example.service.entity.BookProgress;
import com.example.service.entity.User;
import com.example.service.repository.BookProgressRepository;
import com.example.service.repository.BookRepository;
import com.example.service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class BookProgressService {

    @Autowired
    private BookProgressRepository progressRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    public Map<String, Object> createOrUpdateProgress(String username, Long bookId, Integer currentPage) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        Optional<Book> bookOpt = bookRepository.findById(bookId);

        if (!userOpt.isPresent() || !bookOpt.isPresent()) {
            return null;
        }

        User user = userOpt.get();
        Book book = bookOpt.get();

        Optional<BookProgress> existingProgress = progressRepository.findByUserIdAndBookId(user.getId(), bookId);
        BookProgress progress;

        if (existingProgress.isPresent()) {
            progress = existingProgress.get();
            progress.setCurrentPage(currentPage);
            progress.setTotalPagesRead(progress.getTotalPagesRead() + 1);

            // Обновляем время чтения
            if (progress.getLastReadAt() != null) {
                Duration duration = Duration.between(progress.getLastReadAt(), LocalDateTime.now());
                progress.setReadingTimeMinutes(progress.getReadingTimeMinutes() + (int)duration.toMinutes());
            }
        } else {
            progress = new BookProgress();
            progress.setUser(user);
            progress.setBook(book);
            progress.setCurrentPage(currentPage);
            progress.setTotalPagesRead(1);
            progress.setReadingTimeMinutes(0);
        }

        progress.setLastReadAt(LocalDateTime.now());

        if (book.getBookFile() != null && book.getBookFile().getTotalPages() != null) {
            if (currentPage >= book.getBookFile().getTotalPages()) {
                progress.setFinished(true);
            }
        }

        progressRepository.save(progress);

        return convertToMap(progress);
    }

    public Map<String, Object> updateProgress(String username, Long bookId, Integer currentPage) {
        return createOrUpdateProgress(username, bookId, currentPage);
    }

    public Map<String, Object> getProgress(String username, Long bookId) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (!userOpt.isPresent()) {
            return null;
        }

        Optional<BookProgress> progressOpt = progressRepository.findByUserIdAndBookId(userOpt.get().getId(), bookId);
        if (!progressOpt.isPresent()) {
            return null;
        }

        return convertToMap(progressOpt.get());
    }

    private Map<String, Object> convertToMap(BookProgress progress) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", progress.getId());
        map.put("userId", progress.getUser().getId());
        map.put("bookId", progress.getBook().getId());
        map.put("currentPage", progress.getCurrentPage());
        map.put("totalPagesRead", progress.getTotalPagesRead());
        map.put("readingTimeMinutes", progress.getReadingTimeMinutes());
        map.put("lastReadAt", progress.getLastReadAt());
        map.put("isFinished", progress.getFinished());
        map.put("createdAt", progress.getCreatedAt());
        map.put("updatedAt", progress.getUpdatedAt());
        return map;
    }

    public boolean existsProgress(String username, Long bookId) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (!userOpt.isPresent()) {
            return false;
        }
        return progressRepository.existsByUserIdAndBookId(userOpt.get().getId(), bookId);
    }
}
