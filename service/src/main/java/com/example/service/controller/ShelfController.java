package com.example.service.controller;

import com.example.service.entity.BookShelf;
import com.example.service.service.ShelfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shelves")
public class ShelfController {

    @Autowired
    private ShelfService shelfService;

    @PostMapping
    public ResponseEntity<?> createShelf(@RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String description = request.get("description");

            if (name == null || name.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Название полки обязательно"));
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            BookShelf shelf = shelfService.createShelf(username, name, description);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Полка успешно создана",
                    "shelfId", shelf.getId()
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<BookShelf>> getUserShelves() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        List<BookShelf> shelves = shelfService.getUserShelves(username);
        return ResponseEntity.ok(shelves);
    }

    @GetMapping("/{shelfId}")
    public ResponseEntity<?> getShelf(@PathVariable Long shelfId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            BookShelf shelf = shelfService.getShelfWithBooks(shelfId, username);
            return ResponseEntity.ok(shelf);

        } catch (RuntimeException e) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{shelfId}/books/{bookId}")
    public ResponseEntity<?> addBookToShelf(
            @PathVariable Long shelfId,
            @PathVariable Long bookId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            shelfService.addBookToShelf(shelfId, bookId, username);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Книга добавлена на полку"
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{shelfId}/books/{bookId}")
    public ResponseEntity<?> removeBookFromShelf(
            @PathVariable Long shelfId,
            @PathVariable Long bookId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            shelfService.removeBookFromShelf(shelfId, bookId, username);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Книга удалена с полки"
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{shelfId}/move")
    public ResponseEntity<?> moveBookBetweenShelves(
            @PathVariable Long shelfId,
            @RequestBody Map<String, Object> request) {
        try {
            Long bookId = Long.valueOf(request.get("bookId").toString());
            Long newShelfId = Long.valueOf(request.get("newShelfId").toString());

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            shelfService.moveBookToShelf(bookId, shelfId, newShelfId, username);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Книга перемещена на другую полку"
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{shelfId}")
    public ResponseEntity<?> deleteShelf(@PathVariable Long shelfId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            shelfService.deleteShelf(shelfId, username);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Полка удалена"
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
