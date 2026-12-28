package com.ads.adplatform.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 广告位（由媒体网站注册）。 */
@Entity
@Table(name = "slots")
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long memberId;

    public String memberName;

    public String name;

    public String position;

    public String size;

    public double pricePerImpression;

    public double pricePerClick;

    public long impressions;

    public long clicks;

    public double revenue;

    public String createdAt;

    public Slot() {}

    public Slot(Long memberId, String memberName, String name, String position, String size,
                double pricePerImpression, double pricePerClick) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.name = name;
        this.position = position;
        this.size = size;
        this.pricePerImpression = pricePerImpression;
        this.pricePerClick = pricePerClick;
        this.createdAt = com.ads.common.Time.now();
    }
}
