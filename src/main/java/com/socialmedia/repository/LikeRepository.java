package com.socialmedia.repository;

import com.socialmedia.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Integer> {

    boolean existsByUserUserIDAndPostPostID(Integer userID, Integer postID);

    Optional<Like> findByUserUserIDAndPostPostID(Integer userID, Integer postID);

    long countByPostPostID(Integer postID);

    List<Like> findByPostPostID(Integer postID);

    List<Like> findByUserUserID(Integer userID);
    
    List<Like> findByUser_UserIDIn(List<Integer> userIds);  


    @Query("""
SELECT l.post.postID, COUNT(l)FROM Like l
WHERE l.post.postID IN :postIds
GROUP BY l.post.postID
""")
List<Object[]> countLikesByPostIds(@Param("postIds") List<Integer> postIds);


List<Like> findByUserUserIDAndPostPostIDIn(Integer userId, List<Integer> postIds);
    @Query("SELECT COUNT(DISTINCT l.post.postID) FROM Like l")
    long countDistinctPostIds();

    @Query("SELECT COUNT(DISTINCT l.user.userID) FROM Like l")
    long countDistinctUserIds();

    @Query("SELECT l.post.postID FROM Like l GROUP BY l.post.postID ORDER BY COUNT(l) DESC")
    List<Integer> findMostLikedPostIds();

    @Query("SELECT MAX(l.likeId) FROM Like l")
Integer findMaxLikeId();

    @Modifying
    @Transactional
    @Query("DELETE FROM Like l WHERE l.user.userID = :userID AND l.post.postID = :postID")
    void deleteByUserIdAndPostId(@Param("userID") Integer userID,
                                 @Param("postID") Integer postID);


}