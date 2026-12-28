package com.ads.adplatform.repos;

import com.ads.adplatform.entities.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SlotRepo extends JpaRepository<Slot, Long> {
    List<Slot> findByMemberIdOrderByIdAsc(Long memberId);
}
