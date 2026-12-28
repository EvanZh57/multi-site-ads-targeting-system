package com.ads.adplatform.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 平台操作员：把 SSO 用户名映射到平台角色（管理员/广告投放商/广告位提供者）。 */
@Entity
@Table(name = "operators")
public class Operator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false)
    public String ssoUsername;

    /** ADMIN / ADVERTISER / SLOT_PROVIDER */
    @Column(nullable = false)
    public String role;

    public Long memberId;

    public String displayName;

    public Operator() {}

    public Operator(String ssoUsername, String role, Long memberId, String displayName) {
        this.ssoUsername = ssoUsername;
        this.role = role;
        this.memberId = memberId;
        this.displayName = displayName;
    }
}
