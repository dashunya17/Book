package com.example.service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String author;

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
}
