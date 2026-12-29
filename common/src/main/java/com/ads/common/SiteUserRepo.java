package com.ads.common;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteUserRepo extends JpaRepository<SiteUser, Long> {
    SiteUser findByAccount(String account);
}
