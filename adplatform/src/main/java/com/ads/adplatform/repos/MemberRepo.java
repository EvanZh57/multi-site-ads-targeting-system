package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepo extends JpaRepository<Member, Long> {
    Member findByApiKey(String apiKey);
}
