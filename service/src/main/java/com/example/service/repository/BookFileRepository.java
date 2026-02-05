package com.example.service.repository;

import com.example.service.entity.BookFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookFileRepository extends JpaRepository<BookFile, Long> {
    BookFile fileByBookId(Long bookId);
}
