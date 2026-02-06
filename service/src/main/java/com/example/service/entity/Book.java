package com.example.service.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String author;

    @OneToOne(mappedBy = "book", cascade = CascadeType.ALL)
    private BookFile bookFile;
    @ManyToMany(mappedBy = "books")
    private Set<BookShelf> shelves = new HashSet<>();

    protected Book(){}

    public Book(String name, String description, String author){
        this.name = name;
        this.description = description;
        this.author = author;
    }
    @Override
    public String toString(){
        return String.format(
                "Id = "+id+", Название = " + name +", Описание ="+description+", Автор = " +author
        );
    }
    public Long getId(){
        return id;
    }
    public void setId(Long id) {
        this.id = id;}
    public BookFile getBookFile(){
        return bookFile;
    }
    public void setBookFile(BookFile bookFile) {
        this.bookFile = bookFile;
    }
    public String getName(){
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.description = description;
    }
    public String getAuthor(){
        return author;
    }
    public void setAuthor(String author){
        this.author = author;
    }

    public Set<BookShelf> getShelves() {
        return shelves;
    }

    public void setShelves(Set<BookShelf> shelves) {
        this.shelves = shelves;
    }
}
