package com.socialmedia.repository;

import com.socialmedia.entity.Friends;
import com.socialmedia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendsRepository extends JpaRepository<Friends, Integer> {

    @Query("SELECT f FROM Friends f WHERE " +
            "(f.userID1 = :user1 AND f.userID2 = :user2) OR " +
            "(f.userID1 = :user2 AND f.userID2 = :user1)")
    Optional<Friends> findFriendship(@Param("user1") User user1, @Param("user2") User user2);

    @Query("SELECT f FROM Friends f WHERE " +
            "(f.userID1 = :user OR f.userID2 = :user) AND f.status = 'accepted'")
    List<Friends> findAcceptedFriends(@Param("user") User user);

    @Query("""
            SELECT f FROM Friends f
            WHERE (:userId IS NULL OR f.userID1.userID = :userId OR f.userID2.userID = :userId)
              AND (:status IS NULL OR f.status = :status)
              AND (
                    :search IS NULL
                    OR LOWER(f.userID1.username) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(f.userID2.username) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(f.userID1.email) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(f.userID2.email) LIKE LOWER(CONCAT('%', :search, '%'))
                  )
            ORDER BY f.friendshipID
            """)
    List<Friends> findByFilters(@Param("userId") Integer userId,
                                @Param("status") Friends.FriendStatus status,
                                @Param("search") String search);

    List<Friends> findByUserID2AndStatus(User userID2, Friends.FriendStatus status);

    @Query("""
                SELECT
                    CASE
                        WHEN f.userID1.userID = :userId THEN f.userID2.userID
                        ELSE f.userID1.userID
                    END
                FROM Friends f
                WHERE (f.userID1.userID = :userId OR f.userID2.userID = :userId)
                  AND f.status = 'accepted'
            """)
    List<Integer> findFriendIds(@Param("userId") Integer userId);

    @Query("SELECT COALESCE(MAX(f.friendshipID), 0) FROM Friends f")
    Integer getMaxId();
}
