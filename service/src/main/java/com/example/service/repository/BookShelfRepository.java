package com.example.service.repository;

import com.example.service.entity.BookShelf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookShelfRepository extends JpaRepository<BookShelf, Long> {
    List<BookShelf> findByUserId(Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
}
