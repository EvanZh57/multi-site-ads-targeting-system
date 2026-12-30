package com.ads.medianews.repos;

import com.ads.medianews.entities.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepo extends JpaRepository<Subscription, Long> {
    boolean existsByUid2(String uid2);
    void deleteByUid2(String uid2);
}
