package com.ads.medianews.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String title;

    @Column(length = 1000)
    public String body;

    public String category;

    public String author;

    public String time;

    public Article() {}

    public Article(String title, String body, String category, String author, String time) {
        this.title = title;
        this.body = body;
        this.category = category;
        this.author = author;
        this.time = time;
    }
}
