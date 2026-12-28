package com.ads.adplatform.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 广告平台的会员（电商、媒体都是它的会员）。 */
@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String name;

    /** ECOMMERCE / MEDIA */
    @Column(nullable = false)
    public String type;

    public String siteBaseUrl;

    /** 服务端到服务端调用用的会员密钥 */
    @Column(unique = true, nullable = false)
    public String apiKey;

    public boolean approved;

    public String createdAt;

    public Member() {}

    public Member(String name, String type, String siteBaseUrl, String apiKey, boolean approved) {
        this.name = name;
        this.type = type;
        this.siteBaseUrl = siteBaseUrl;
        this.apiKey = apiKey;
        this.approved = approved;
        this.createdAt = com.ads.common.Time.now();
    }
}
