package com.ads.mediadouyin.entities;

import com.ads.common.Time;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 视频评论。 */
@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long itemId;

    public String author;

    @Column(length = 500)
    public String content;

    public String time;

    public Comment() {}

    public Comment(Long itemId, String author, String content) {
        this.itemId = itemId;
        this.author = author;
        this.content = content;
        this.time = Time.now();
    }
}
