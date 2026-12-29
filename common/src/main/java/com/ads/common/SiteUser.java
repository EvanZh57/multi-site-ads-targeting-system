package com.ads.common;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 消费站点的本地账号（first-party），每个站点各有一份自己的表。
 * account 存归一化后的邮箱或手机号（带 email:/phone: 前缀），用于在本站登录。
 * 跨站身份由 UID2 算子派生的 uid2 负责，本表只记录本站账号。
 */
@Entity
@Table(name = "site_users")
public class SiteUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false)
    public String account;

    @Column(nullable = false)
    public String passwordHash;

    public String displayName;

    public String label;

    public String createdAt;

    public SiteUser() {}

    public SiteUser(String account, String passwordHash, String displayName, String label) {
        this.account = account;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.label = label;
        this.createdAt = Time.now();
    }
}
