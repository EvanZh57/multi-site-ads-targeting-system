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

    public long likes;

    /** 转发次数。 */
    @Column(nullable = false, columnDefinition = "bigint default 0")
    public long reposts;

    /** 点过赞的用户 uid2，逗号分隔，用于去重与「已赞」状态。 */
    @Column(length = 4000)
    public String likedUids;

    public String time;

    public Video() {}

    public Video(String title, String author, String cover, long likes, String time) {
        this.title = title;
        this.author = author;
        this.cover = cover;
        this.likes = likes;
        this.likedUids = "";
        this.time = time;
    }

    /** 点赞数的展示文案：超过一万用「x.x万」形式，与短视频站的习惯一致。 */
    public String likesText() {
        if (likes >= 10000) return String.format("%.1f万", likes / 10000.0);
        return String.valueOf(likes);
    }
}
