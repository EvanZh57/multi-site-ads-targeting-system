package com.ads.ecommerce.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 本地记录的上报行为日志（电商侧留档）。 */
@Entity
@Table(name = "behavior_logs")
public class BehaviorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long userId;

    public Long productId;

    public Long categoryId;

    public String categoryName;

    @Column(length = 1000)
    public String keywords;

    public String eventType;

    public String time;

    public BehaviorLog() {}

    public BehaviorLog(Long userId, Long productId, Long categoryId, String categoryName, String keywords, String eventType) {
        this.userId = userId;
        this.productId = productId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.keywords = keywords;
        this.eventType = eventType;
        this.time = com.ads.common.Time.now();
    }
}
