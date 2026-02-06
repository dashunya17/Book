package com.example.service.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "book_files")
public class BookFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileName;
    private String originalFileName;
    private String filePath;
    private Long fileSize;
    private String contentType;
    @OneToOne
    @JoinColumn(name = "book_id", referencedColumnName = "id")
    private Book book;
    private String htmlFilePath;
    @Enumerated(EnumType.STRING)
    private ConversionStatus conversionStatus = ConversionStatus.PENDING;
    private Integer conversionProgress = 0;
    private Integer totalPages;
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;
    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
        updateAt = LocalDateTime.now();
    }
    @PreUpdate
    protected void onUpdate(){
        updateAt = LocalDateTime.now();
    }

    public BookFile() {
    }
    public BookFile(String fileName, String originalFileName, String filePath, Long fileSize, String contentType,Book book,String htmlFilePath,ConversionStatus conversionStatus, Integer conversionProgress, Integer totalPages){
        this.fileName = fileName;
        this.originalFileName =originalFileName;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.book= book;
        this.htmlFilePath =htmlFilePath;
        this.conversionProgress = conversionProgress;
        this.totalPages =totalPages;
    }
    public Long getId(){
        return id;
    }
    public void setId(long id){
        this.id = id;
    }
    public String getFileName(){
        return fileName;
    }
    public void setFileName(String fileName){
        this.fileName = fileName;
    }
    public String getOriginalFileName(){
        return originalFileName;
    }
    public void setOriginalFileName(String originalFileName){
        this.originalFileName = originalFileName;
    }
    public String getFilePath(){
        return filePath;
    }
    public void setFilePath(String filePath){
        this.filePath = filePath;
    }
    public Long getFileSize(){
        return fileSize;
    }
    public void setFileSize(Long fileSize){
        this.fileSize = fileSize;
    }
    public String getContentType(){
        return contentType;
    }
    public void setContentType(String contentType){
        this.contentType = contentType;
    }
    public Book getBook (){
        return book;
    }
    public void setBook(Book book){
        this.book = book;
    }
    public String getHtmlFilePath(){
        return htmlFilePath;
    }
    public void setHtmlFilePath(String htmlFilePath){
        this.htmlFilePath= htmlFilePath;
    }
    public ConversionStatus getConversionStatus(){
        return conversionStatus;
    }
    public void setConversionStatus(ConversionStatus conversionStatus){
        this.conversionStatus =conversionStatus;
    }
    public Integer getConversionProgress(){
        return conversionProgress;
    }
    public void setConversionProgress(Integer conversionProgress) {
        this.conversionProgress = conversionProgress;
    }
    public Integer getTotalPages (){
        return totalPages;
    }
    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }
    public LocalDateTime getCreatedAt (){
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
    }
    public LocalDateTime getUpdateAt(){
        return updateAt;
    }
    public void setUpdateAt(LocalDateTime updateAt) {
        this.updateAt = updateAt;
    }
    public enum ConversionStatus{
        PENDING, PROCESSING, COMPLETED, FAILED
    }
    @Override
    public String toString(){
        return "BookFile: id = "+ id +" fileName = "+ fileName + " originalFileName = "+ originalFileName+  " filePath = "+ filePath+ " fileSize = "+ fileSize + " contentType = " + contentType +" book = "+ book+ " htmlFilePath = "+ htmlFilePath+ " conversionStatus = "+ conversionStatus+ " conversionProgress = " + conversionProgress + " totalPages = "+ totalPages + " createdAt = "+ createdAt +" updateAt = "+ updateAt;
    }
}
