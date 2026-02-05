package com.example.service.repository;

import com.example.service.entity.BookProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookProgressRepository extends JpaRepository<BookProgress, Long> {
    Optional<BookProgress> findByUserIdandBookId(Long userId, Long bookId);
    boolean existsByUserIdAndBookId(Long userId, Long bookId);
}
