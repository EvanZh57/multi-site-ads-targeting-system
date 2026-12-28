package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Ad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdRepo extends JpaRepository<Ad, Long> {
    List<Ad> findByStatus(String status);

    List<Ad> findByMemberIdOrderByIdDesc(Long memberId);

    List<Ad> findByAdvertiserUsernameOrderByIdDesc(String advertiserUsername);
}
