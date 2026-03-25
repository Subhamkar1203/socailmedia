package com.socialmedia.repository;

import com.socialmedia.entity.Like;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Integer> {

    boolean existsByUserIdAndPostId(Integer userId, Integer postId);

    Optional<Like> findByUserIdAndPostId(Integer userId, Integer postId);

    long countByPostId(Integer postId);

    List<Like> findByPostId(Integer postId);

    List<Like> findByUserId(Integer userId);

    List<Like> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    @Modifying
    @Transactional
    void deleteByUserIdAndPostId(Integer userId, Integer postId);
}
