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

    // Find any existing friendship or request between two users (both directions)
    @Query("SELECT f FROM Friends f WHERE " +
            "(f.userID1 = :user1 AND f.userID2 = :user2) OR " +
            "(f.userID1 = :user2 AND f.userID2 = :user1)")
    Optional<Friends> findFriendship(@Param("user1") User user1, @Param("user2") User user2);

    // Get all accepted friendships for a user (both directions)
    @Query("SELECT f FROM Friends f WHERE " +
            "(f.userID1 = :user OR f.userID2 = :user) AND f.status = 'accepted'")
    List<Friends> findAcceptedFriends(@Param("user") User user);

    // Get all pending requests where this user is the receiver
    List<Friends> findByUserID2AndStatus(User userID2, Friends.FriendStatus status);
}