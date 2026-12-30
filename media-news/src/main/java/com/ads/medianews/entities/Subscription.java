package com.ads.medianews.entities;

import com.ads.common.Time;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 新闻订阅（每日早报）。一个消费者（按 uid2）只能订阅一次。 */
@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true)
    public String uid2;

    public String time;

    public Subscription() {}

    public Subscription(String uid2) {
        this.uid2 = uid2;
        this.time = Time.now();
    }
}
