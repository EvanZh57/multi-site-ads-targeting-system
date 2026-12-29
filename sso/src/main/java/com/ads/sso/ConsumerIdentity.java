package com.ads.sso;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** UID2 算子维护的伪匿名身份注册表（可选留存，便于查看谁已授权）。 */
@Entity
@Table(name = "consumer_identities")
public class ConsumerIdentity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false)
    public String uid2;

    public String type;

    public String label;

    public String createdAt;

    public ConsumerIdentity() {}

    public ConsumerIdentity(String uid2, String type, String label) {
        this.uid2 = uid2;
        this.type = type;
        this.label = label;
        this.createdAt = com.ads.common.Time.now();
    }
}
