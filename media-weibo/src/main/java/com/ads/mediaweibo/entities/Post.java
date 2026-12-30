package com.ads.mediaweibo.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String author;

    public String avatar;

    @Column(length = 500)
    public String text;

    public String image;

    public long likes;

    /** 转发次数。 */
    @Column(nullable = false, columnDefinition = "bigint default 0")
    public long reposts;

    /** 点过赞的用户 uid2，逗号分隔，用于去重与「已赞」状态。 */
    @Column(length = 4000)
    public String likedUids;

    public String time;

    public Post() {}

    public Post(String author, String avatar, String text, String image, long likes, String time) {
        this.author = author;
        this.avatar = avatar;
        this.text = text;
        this.image = image;
        this.likes = likes;
        this.likedUids = "";
        this.time = time;
    }
}
