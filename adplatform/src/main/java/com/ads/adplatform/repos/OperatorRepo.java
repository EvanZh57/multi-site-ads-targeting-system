package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Operator;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperatorRepo extends JpaRepository<Operator, Long> {
    Operator findBySsoUsername(String ssoUsername);
}
