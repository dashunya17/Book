package com.example.service.controller;

import com.example.service.entity.Book;
import com.example.service.entity.BookFile;
import com.example.service.service.BookConversionService;
import com.example.service.service.BookFileStorageService;
import com.example.service.service.BookProgressService;
import com.example.service.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookUploadController {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookFileStorageService fileStorageService;

    @Autowired
    private BookConversionService conversionService;

    @Autowired
    private BookProgressService bookProgressService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadBook(
            @RequestParam("title") String title,
            @RequestParam("author") String author,
            @RequestParam("description") String description,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Файл не выбран"));
        }

        try {
            Book book = new Book(title, description, author);
            Book savedBook = bookService.createBook(book);

            BookFile bookFile = fileStorageService.saveBookFile(file, savedBook);
            book.setBookFile(bookFile);
            bookService.updateBook(savedBook.getId(), book);

            conversionService.convertBookToHtmlAsync(bookFile.getId());

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                String username = auth.getName();
                bookProgressService.createOrUpdateProgress(username, savedBook.getId(), 1);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Книга успешно загружена");
            response.put("bookId", savedBook.getId());
            response.put("fileName", bookFile.getOriginalFileName());
            response.put("conversionStatus", "PENDING");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Ошибка при загрузке файла: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<?> getBookFile(@PathVariable Long id) {
        try {
            Book book = bookService.getBookById(id);
            if (book == null || book.getBookFile() == null) {
                return ResponseEntity.notFound().build();
            }

            BookFile bookFile = book.getBookFile();
            Map<String, Object> response = new HashMap<>();
            response.put("fileName", bookFile.getOriginalFileName());
            response.put("fileSize", bookFile.getFileSize());
            response.put("contentType", bookFile.getContentType());
            response.put("conversionStatus", bookFile.getConversionStatus());
            response.put("conversionProgress", bookFile.getConversionProgress());
            response.put("totalPages", bookFile.getTotalPages());
            response.put("createdAt", bookFile.getCreatedAt());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/html")
    public ResponseEntity<?> getBookHtml(@PathVariable Long id) {
        try {
            Book book = bookService.getBookById(id);
            if (book == null || book.getBookFile() == null) {
                return ResponseEntity.notFound().build();
            }

            BookFile bookFile = book.getBookFile();
            if (bookFile.getConversionStatus() != BookFile.ConversionStatus.COMPLETED) {
                Map<String, Object> response = new HashMap<>();
                response.put("status", bookFile.getConversionStatus());
                response.put("progress", bookFile.getConversionProgress());
                response.put("message", "Книга еще конвертируется");
                return ResponseEntity.ok(response);
            }

            String htmlContent = fileStorageService.loadHtmlContext(bookFile);
            return ResponseEntity.ok()
                    .header("Content-Type", "text/html; charset=UTF-8")
                    .body(htmlContent);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/progress")
    public ResponseEntity<?> getReadingProgress(@PathVariable Long id) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Требуется авторизация"));
            }

            String username = auth.getName();
            Map<String, Object> progress = bookProgressService.getProgress(username, id);

            if (progress == null) {
                return ResponseEntity.ok(Map.of("currentPage", 1, "totalPages", 0));
            }

            return ResponseEntity.ok(progress);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/progress")
    public ResponseEntity<?> updateReadingProgress(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer currentPage = request.get("currentPage");
            if (currentPage == null || currentPage < 1) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Некорректный номер страницы"));
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Требуется авторизация"));
            }

            String username = auth.getName();
            Map<String, Object> progress = bookProgressService.updateProgress(username, id, currentPage);

            return ResponseEntity.ok(progress);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}