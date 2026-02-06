package com.example.service.repository;

import com.example.service.entity.BookProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookProgressRepository extends JpaRepository<BookProgress, Long> {
    @Query("SELECT bp FROM BookProgress bp WHERE bp.user.id = :userId AND bp.book.id = :bookId")
    Optional<BookProgress> findByUserIdAndBookId(@Param("userId") Long userId, @Param("bookId") Long bookId); // ИЗМЕНИТЬ ИМЯ МЕТОДА!

    @Query("SELECT CASE WHEN COUNT(bp) > 0 THEN true ELSE false END FROM BookProgress bp WHERE bp.user.id = :userId AND bp.book.id = :bookId")
    boolean existsByUserIdAndBookId(@Param("userId") Long userId, @Param("bookId") Long bookId);
}
