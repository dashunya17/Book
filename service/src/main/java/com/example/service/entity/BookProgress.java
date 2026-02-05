package com.example.service.entity;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;

import java.time.LocalDateTime;

@Entity
@Table(name = "book_progress", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "book_id"})
})
public class BookProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = " user_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    private Integer currentPage = 1;
    private Integer totalPagesRead = 0;
    private Integer readingTimeMinutes = 0;
    private LocalDateTime lastReadAt;
    private Boolean isFinished = false;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        lastReadAt = LocalDateTime.now();
    }
    @PrePersist
    protected void onUpdate(){
        updatedAt = LocalDateTime.now();
        lastReadAt = LocalDateTime.now();
    }
    public BookProgress(){
    }
    public BookProgress(User user, Book book, Integer currentPage, Integer totalPagesRead, Integer readingTimeMinutes, LocalDateTime lastReadAt,Boolean isFinished){
        this.user = user;
        this.book = book;
        this.currentPage = currentPage;
        this.totalPagesRead = totalPagesRead;
        this.readingTimeMinutes = readingTimeMinutes;
        this.lastReadAt = lastReadAt;
        this.isFinished = isFinished;
    }
    public Long getId(){
        return id;
    }
    public void setId(Long id ){
        this.id = id;
    }
    public User getUser(){
        return user;
    }
    public void setUser(User user){
        this.user = user;
    }
    public Book getBook(){
        return book;
    }
    public void setBook(Book book) {
        this.book = book;
    }
    public Integer getCurrentPage() {
        return currentPage;
    }
    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getTotalPagesRead() {
        return totalPagesRead;
    }

    public void setTotalPagesRead(Integer totalPagesRead) {
        this.totalPagesRead = totalPagesRead;
    }

    public Integer getReadingTimeMinutes() {
        return readingTimeMinutes;
    }

    public void setReadingTimeMinutes(Integer readingTimeMinutes) {
        this.readingTimeMinutes = readingTimeMinutes;
    }

    public LocalDateTime getLastReadAt() {
        return lastReadAt;
    }

    public void setLastReadAt(LocalDateTime lastReadAt) {
        this.lastReadAt = lastReadAt;
    }

    public Boolean getFinished() {
        return isFinished;
    }

    public void setFinished(Boolean finished) {
        isFinished = finished;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    @Override
    public String toString(){
        return "BookProgress: id = "+ id+ " User = "+ user +" Book = " +book+ " currentPage = "+currentPage+ " totalPagesRead = "+ totalPagesRead + " readingTimeMinutes = "+ readingTimeMinutes+ " lastReadAt = "+ lastReadAt + " isFinished = "+isFinished+" createdAt = " +createdAt+ "updatedAt"+ updatedAt;
    }

}
