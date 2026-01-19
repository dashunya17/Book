package com.example.service.controller;

import com.example.service.entity.Book;
import com.example.service.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/books")
public class BookController {

    private BookRepository bookRepository;
    public BookController(BookRepository bookRepository){
        this.bookRepository = bookRepository;
    }
    //чтение всех книг
    @GetMapping
    public List<Book> getAllBooks(){
        return bookRepository.findAll();
    }
    //чтение книг по id
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById (@PathVariable Long id){
        return bookRepository.findById(id)
                .map(book -> ResponseEntity.ok(book))
                .orElse(ResponseEntity.notFound().build());
    }
    //создание новой книги
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book){
        Book savedBook = bookRepository.save(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
    }
    //Обновление уже существующей книги
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book bookDetails){
        return bookRepository.findById(id)
                .map(existingBook ->{
                    existingBook.setName(bookDetails.getName());
                    existingBook.setDescription(bookDetails.getDescription());
                    existingBook.setAuthor(bookDetails.getAuthor());
                    Book updatedBook = bookRepository.save(existingBook);
                    return ResponseEntity.ok(updatedBook);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    //удаление книги по id 
    @DeleteMapping ("/{id}")
    public ResponseEntity<Void> delereBook(@PathVariable Long id){
        if(bookRepository.existsById(id)){
            bookRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }else{
            return ResponseEntity.notFound().build();
        }

    }
}
