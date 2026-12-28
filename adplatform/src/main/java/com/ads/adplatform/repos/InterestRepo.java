package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Interest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterestRepo extends JpaRepository<Interest, Long> {
    Interest findByUserIdAndCategoryId(Long userId, Long categoryId);

    List<Interest> findByUserIdOrderByWeightDesc(Long userId);
}
