package com.ads.ecommerce.repos;

import com.ads.ecommerce.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepo extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUid2OrderByIdAsc(String uid2);

    CartItem findByUid2AndProductId(String uid2, Long productId);
}
