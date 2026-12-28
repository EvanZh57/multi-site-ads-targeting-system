package com.ads.mediaweibo.repos;

import com.ads.mediaweibo.entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepo extends JpaRepository<Post, Long> {
}
