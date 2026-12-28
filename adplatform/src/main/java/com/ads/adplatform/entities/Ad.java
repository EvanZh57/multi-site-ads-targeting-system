package com.ads.adplatform.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 广告（由电商商家提交、平台审核、媒体投放）。 */
@Entity
@Table(name = "ads")
public class Ad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long memberId;

    public String advertiserUsername;

    public String productName;

    public String title;

    @Column(length = 1000)
    public String material;

    public String image;

    public Long categoryId;

    public String categoryName;

    public double totalBudget;

    public double remainingBudget;

    /** 出价（影响排序） */
    public double bidPrice;

    /** PENDING / APPROVED / REJECTED */
    public String status;

    public boolean paused;

    public String reviewComment;

    public long impressions;

    public long clicks;

    public double cost;

    public String createdAt;

    public Ad() {}

    public Ad(Long memberId, String advertiserUsername, String productName, String title, String material,
              String image, Long categoryId, String categoryName, double totalBudget, double bidPrice) {
        this.memberId = memberId;
        this.advertiserUsername = advertiserUsername;
        this.productName = productName;
        this.title = title;
        this.material = material;
        this.image = image;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalBudget = totalBudget;
        this.remainingBudget = totalBudget;
        this.bidPrice = bidPrice;
        this.status = "PENDING";
        this.paused = false;
        this.createdAt = com.ads.common.Time.now();
    }
}
