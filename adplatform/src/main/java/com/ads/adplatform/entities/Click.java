package com.ads.adplatform.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 点击记录。 */
@Entity
@Table(name = "clicks")
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long adId;

    public Long slotId;

    public Long userId;

    public Long mediaMemberId;

    public String time;

    public Click() {}

    public Click(Long adId, Long slotId, Long userId, Long mediaMemberId) {
        this.adId = adId;
        this.slotId = slotId;
        this.userId = userId;
        this.mediaMemberId = mediaMemberId;
        this.time = com.ads.common.Time.now();
    }
}
