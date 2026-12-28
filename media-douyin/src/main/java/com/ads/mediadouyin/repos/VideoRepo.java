package com.ads.mediadouyin.repos;

import com.ads.mediadouyin.entities.Video;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepo extends JpaRepository<Video, Long> {
}
