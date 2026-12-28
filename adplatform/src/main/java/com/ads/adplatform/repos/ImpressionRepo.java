package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Impression;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImpressionRepo extends JpaRepository<Impression, Long> {
}
