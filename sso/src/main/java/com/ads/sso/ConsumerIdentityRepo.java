package com.ads.sso;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumerIdentityRepo extends JpaRepository<ConsumerIdentity, Long> {
    ConsumerIdentity findByUid2(String uid2);
}
