package com.example.service.repository;

import com.example.service.entity.BookFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookFileRepository extends JpaRepository<BookFile, Long> {
    @Query("SELECT bf FROM BookFile bf WHERE bf.book.id = :bookId")
    BookFile findByBookId(@Param("bookId") Long bookId);
}
