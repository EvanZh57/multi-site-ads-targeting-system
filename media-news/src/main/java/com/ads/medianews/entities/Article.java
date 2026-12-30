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

    /** 配图（emoji），详情页展示并可点击放大。 */
    public String image;

    public String time;

    public long likes;

    /** 转发次数。 */
    @Column(nullable = false, columnDefinition = "bigint default 0")
    public long reposts;

    /** 点过赞的用户 uid2，逗号分隔，用于去重与「已赞」状态。 */
    @Column(length = 4000)
    public String likedUids;

    public Article() {}

    public Article(String title, String body, String category, String author, String time, String image) {
        this.title = title;
        this.body = body;
        this.category = category;
        this.author = author;
        this.time = time;
        this.image = image;
        this.likes = 0;
        this.likedUids = "";
    }
}
