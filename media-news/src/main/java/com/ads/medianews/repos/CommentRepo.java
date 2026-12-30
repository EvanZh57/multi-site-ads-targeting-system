package com.ads.medianews.repos;

import com.ads.medianews.entities.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepo extends JpaRepository<Comment, Long> {
    List<Comment> findByItemIdOrderByIdDesc(Long itemId);
    long countByItemId(Long itemId);
}
