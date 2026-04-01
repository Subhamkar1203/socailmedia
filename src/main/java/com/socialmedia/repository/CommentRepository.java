package com.socialmedia.repository;

import com.socialmedia.entity.Comments;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comments, Integer> {

    List<Comments> findByUser_UserIDIn(List<Integer> userIDs);

    List<Comments> findByPost_PostID(Integer postID);
    @Query("SELECT c FROM Comments c JOIN FETCH c.user JOIN FETCH c.post WHERE c.post.postID IN :postIds")
    List<Comments> findByPost_PostIDIn(@Param("postIds") List<Integer> postIds);

    @Query("SELECT c FROM Comments c JOIN FETCH c.user JOIN FETCH c.post WHERE c.post.postID = :postId")
    List<Comments> findByPostIdWithUser(@Param("postId") Integer postId);

    @Query("SELECT COALESCE(MAX(c.commentId), 0) FROM Comments c")
    Integer findMaxCommentId();
}