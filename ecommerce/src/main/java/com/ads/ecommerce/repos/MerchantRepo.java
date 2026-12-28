package com.ads.ecommerce.repos;

import com.ads.ecommerce.entities.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantRepo extends JpaRepository<Merchant, Long> {
    Merchant findBySsoUsername(String ssoUsername);
}
