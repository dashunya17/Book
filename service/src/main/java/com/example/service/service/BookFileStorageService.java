package com.example.service.service;

import com.example.service.entity.BookFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class BookFileStorageService {
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;
    @Value("${app.books.dir:books}")
    private String booksDir;
    @Value("${app.html.dir:html-books}")
    private String htmlDir;

    public BookFile saveBookFile(MultipartFile file, com.example.service.entity.Book book) throws IOException{
        Path bookPath = Paths.get(uploadDir,booksDir);
        Path htmlPath = Paths.get(uploadDir, htmlDir);
        Files.createDirectories(bookPath);
        Files.createDirectories(htmlPath);

        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        String fileName = UUID.randomUUID().toString() + fileExtension;

        Path targetLocation = bookPath.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        BookFile bookFile = new BookFile();
        bookFile.setOriginalFileName(originalFileName);
        bookFile.setFileName(fileName);
        bookFile.setFilePath(targetLocation.toString());
        bookFile.setFileSize(file.getSize());
        bookFile.setContentType(file.getContentType());
        bookFile.setBook(book);
        return bookFile;
    }
    public Path getBookFilePath(BookFile bookFile){
        return Paths.get(bookFile.getFilePath());
    }
    public Path getHtmlFilePath(BookFile bookFile){
        if(bookFile.getHtmlFilePath() == null){
            String htmlFileName = bookFile.getFileName().replaceFirst("[.][^.]+$", ""+ ".html");
            return Paths.get(uploadDir, htmlDir, htmlFileName);
        }
        return Paths.get(bookFile.getHtmlFilePath());
    }
    public void saveHtmlContent(BookFile bookFile, String htmlContent) throws IOException{
        Path htmlPath = getHtmlFilePath(bookFile);
        Files.writeString(htmlPath, htmlContent);
        bookFile.setHtmlFilePath(htmlPath.toString());
    }
    private String getFileExtension(String fileName){
        if(fileName == null) return "";
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : "";
    }
    public byte [] loadBookFile(BookFile bookFile) throws IOException{
        Path filePath = getBookFilePath(bookFile);
        return Files.readAllBytes(filePath);
    }
    public String loadHtmlContext(BookFile bookFile) throws IOException{
        Path htmlPath = getHtmlFilePath(bookFile);
        return Files.readString(htmlPath);
    }
}
