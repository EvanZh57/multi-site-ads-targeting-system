package com.ads.mediadouyin.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "videos")
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String title;

    public String author;

    public String cover;

    @Column(length = 50)
    public String likes;

    public String time;

    public Video() {}

    public Video(String title, String author, String cover, String likes, String time) {
        this.title = title;
        this.author = author;
        this.cover = cover;
        this.likes = likes;
        this.time = time;
    }
}
