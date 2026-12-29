package com.ads.adplatform.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 用户兴趣档案：某用户对某类目的兴趣权重（精准推荐的核心）。 */
@Entity
@Table(name = "interests")
public class Interest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    /** UID2 伪匿名身份（跨站一致）。 */
    @Column(nullable = false)
    public String uid2;

    public Long categoryId;

    public String categoryName;

    public long weight;

    @Column(length = 2000)
    public String keywords;

    public String updatedAt;

    public Interest() {}

    public Interest(String uid2, Long categoryId, String categoryName) {
        this.uid2 = uid2;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.weight = 0;
        this.keywords = "";
        this.updatedAt = com.ads.common.Time.now();
    }
}
