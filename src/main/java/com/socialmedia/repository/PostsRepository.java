package com.socialmedia.repository;

import com.socialmedia.entity.Posts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostsRepository extends JpaRepository<Posts, Integer> {

    List<Posts> findByUser_UserID(Integer userID);

    List<Posts> findByUser_UserIDIn(List<Integer> userIds);

    @Query("SELECT COALESCE(MAX(p.postID), 0) FROM Posts p")
    Integer findMaxPostId();
}