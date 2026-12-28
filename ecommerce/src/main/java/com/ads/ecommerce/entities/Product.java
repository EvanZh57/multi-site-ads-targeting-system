package com.ads.ecommerce.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;

    public Long categoryId;

    public String categoryName;

    public double price;

    @Column(length = 500)
    public String description;

    public String image;

    public long sales;

    public Product() {}

    public Product(String name, Long categoryId, String categoryName, double price, String description, String image, long sales) {
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.price = price;
        this.description = description;
        this.image = image;
        this.sales = sales;
    }
}
