package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Click;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClickRepo extends JpaRepository<Click, Long> {
}
