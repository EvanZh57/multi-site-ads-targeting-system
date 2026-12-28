package com.ads.ecommerce.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 电商侧的商家（广告投放商属于电商商家）。 */
@Entity
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true)
    public String ssoUsername;

    public String shopName;

    public Merchant() {}

    public Merchant(String ssoUsername, String shopName) {
        this.ssoUsername = ssoUsername;
        this.shopName = shopName;
    }
}
