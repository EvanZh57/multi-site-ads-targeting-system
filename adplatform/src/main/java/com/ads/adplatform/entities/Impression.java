package com.ads.adplatform.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 曝光记录。 */
@Entity
@Table(name = "impressions")
public class Impression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long adId;

    public Long slotId;

    public String uid2;

    public Long mediaMemberId;

    public String time;

    public Impression() {}

    public Impression(Long adId, Long slotId, String uid2, Long mediaMemberId) {
        this.adId = adId;
        this.slotId = slotId;
        this.uid2 = uid2;
        this.mediaMemberId = mediaMemberId;
        this.time = com.ads.common.Time.now();
    }
}
