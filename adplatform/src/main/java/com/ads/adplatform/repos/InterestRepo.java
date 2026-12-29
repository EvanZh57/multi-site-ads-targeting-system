package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Interest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterestRepo extends JpaRepository<Interest, Long> {
    Interest findByUid2AndCategoryId(String uid2, Long categoryId);

    List<Interest> findByUid2OrderByWeightDesc(String uid2);
}
