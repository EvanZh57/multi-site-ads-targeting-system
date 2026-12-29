package com.ads.ecommerce.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 登录用户的购物车条目，以 uid2 伪匿名身份为键。 */
@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String uid2;

    public Long productId;

    public int quantity;

    public String createdAt;

    public CartItem() {}

    public CartItem(String uid2, Long productId, int quantity) {
        this.uid2 = uid2;
        this.productId = productId;
        this.quantity = quantity;
        this.createdAt = com.ads.common.Time.now();
    }
}
