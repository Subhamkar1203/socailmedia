package com.socialmedia.repository;

import com.socialmedia.entity.Posts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PostsRepository extends JpaRepository<Posts, Integer> {
    List<Posts> findByUser_UserID(Integer userID);
}