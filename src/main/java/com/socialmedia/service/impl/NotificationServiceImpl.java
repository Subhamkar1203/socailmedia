package com.socialmedia.service.impl;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import com.socialmedia.model.ApiEndpoint;
import com.socialmedia.model.Member;
import com.socialmedia.repository.NotificationRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.NotificationService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    private NotificationResponseDTO toDTO(Notification n) {
        return new NotificationResponseDTO(
                n.getNotificationID(),
                n.getUser().getUserID(),
                n.getUser().getUsername(),
                n.getContent(),
                n.getTimestamp());
    }

    @Override
    public List<NotificationResponseDTO> getNotifications(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new RuntimeException("User not found: " + userID));

        return notificationRepository.findByUserOrderByTimestampDesc(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public String deleteNotification(Integer notificationID, Integer userID) {

        Notification notification = notificationRepository.findById(notificationID)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationID));

        if (!notification.getUser().getUserID().equals(userID)) {
            throw new RuntimeException("This notification does not belong to user: " + userID);
        }

        notificationRepository.delete(notification);
        return "Notification " + notificationID + " deleted successfully.";
    }

    @Service
    public static class MemberService {

        private final List<Member> members = new ArrayList<>();

        @PostConstruct
        public void initMembers() {
            members.clear();

            members.add(new Member(
                    1,
                    "Subham Kar",
                    "subhamkar1203@gmail.com",
                    "Auth & User Management",
                    "/images/subham.jpg",
                    List.of(
                            new ApiEndpoint("POST", "/api/auth/register", "Registers a new user", """
                                    {
                                      "userId": 101,
                                      "username": "subham_dev",
                                      "email": "subham@example.com",
                                      "status": "registered",
                                      "createdAt": "2024-01-15T10:30:00Z"
                                    }
                                    """),
                            new ApiEndpoint("POST", "/api/auth/login", "Authenticates user and returns JWT token", """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.xxxxx",
                                      "userId": 101,
                                      "username": "subham_dev",
                                      "expiresIn": 3600,
                                      "status": "success"
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/users/{id}", "Fetch user profile by ID", """
                                    {
                                      "userId": 101,
                                      "username": "subham_dev",
                                      "fullName": "Subham",
                                      "bio": "Backend Developer",
                                      "followers": 240,
                                      "following": 180,
                                      "posts": 35
                                    }
                                    """),
                            new ApiEndpoint("PUT", "/api/users/{id}", "Update user profile", """
                                    {
                                      "userId": 101,
                                      "username": "subham_dev",
                                      "bio": "Updated bio here",
                                      "status": "profile updated successfully"
                                    }
                                    """)
                    )
            ));

            members.add(new Member(
                    2,
                    "Ribhu Mukherjee",
                    "reebhu26@gmail.com",
                    "Posts & Feed",
                    "/images/ribhu.jpg",
                    List.of(
                            new ApiEndpoint("POST", "/api/posts", "Create a new post", """
                                    {
                                      "postId": 501,
                                      "content": "Just deployed a new feature!",
                                      "author": "ribhu_dev",
                                      "createdAt": "2024-01-15T11:00:00Z",
                                      "likes": 0,
                                      "comments": 0
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/posts/feed", "Get personalized feed", """
                                    {
                                      "posts": [
                                        {
                                          "postId": 501,
                                          "content": "Just deployed!",
                                          "author": "ribhu_dev",
                                          "likes": 12
                                        },
                                        {
                                          "postId": 498,
                                          "content": "Hello World!",
                                          "author": "subham_dev",
                                          "likes": 34
                                        }
                                      ],
                                      "total": 2,
                                      "page": 1
                                    }
                                    """),
                            new ApiEndpoint("DELETE", "/api/posts/{id}", "Delete a post", """
                                    {
                                      "postId": 501,
                                      "status": "deleted",
                                      "deletedAt": "2024-01-15T12:00:00Z"
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/posts/{id}", "Get single post by ID", """
                                    {
                                      "postId": 501,
                                      "content": "Just deployed a new feature!",
                                      "author": "ribhu_dev",
                                      "likes": 12,
                                      "comments": 3,
                                      "createdAt": "2024-01-15T11:00:00Z"
                                    }
                                    """)
                    )
            ));

            members.add(new Member(
                    3,
                    "Md Faishal Anis",
                    "mdfaishalanis@gmail.com",
                    "Comments & Reactions",
                    "/images/faizal.jpg",
                    List.of(
                            new ApiEndpoint("POST", "/api/comments", "Add a comment to a post", """
                                    {
                                      "commentId": 301,
                                      "postId": 501,
                                      "author": "faizal_dev",
                                      "content": "Great post!",
                                      "createdAt": "2024-01-15T11:30:00Z"
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/comments/{postId}", "Get all comments for a post", """
                                    {
                                      "postId": 501,
                                      "comments": [
                                        {
                                          "commentId": 301,
                                          "author": "faizal_dev",
                                          "content": "Great post!"
                                        },
                                        {
                                          "commentId": 302,
                                          "author": "suborna_dev",
                                          "content": "Well done!"
                                        }
                                      ],
                                      "total": 2
                                    }
                                    """),
                            new ApiEndpoint("POST", "/api/reactions", "Add a like/reaction to a post", """
                                    {
                                      "reactionId": 201,
                                      "postId": 501,
                                      "userId": 103,
                                      "type": "LIKE",
                                      "status": "reaction added"
                                    }
                                    """),
                            new ApiEndpoint("DELETE", "/api/comments/{id}", "Delete a comment", """
                                    {
                                      "commentId": 301,
                                      "status": "deleted",
                                      "deletedAt": "2024-01-15T13:00:00Z"
                                    }
                                    """)
                    )
            ));

            members.add(new Member(
                    4,
                    "Subarna Basak",
                    "subarnabasak3@gmail.com",
                    "Followers & Connections",
                    "/images/suborna.jpg",
                    List.of(
                            new ApiEndpoint("POST", "/api/follow", "Follow a user", """
                                    {
                                      "followId": 401,
                                      "followerId": 104,
                                      "followingId": 101,
                                      "status": "following",
                                      "createdAt": "2024-01-15T09:00:00Z"
                                    }
                                    """),
                            new ApiEndpoint("DELETE", "/api/follow/{id}", "Unfollow a user", """
                                    {
                                      "followId": 401,
                                      "status": "unfollowed",
                                      "unfollowedAt": "2024-01-15T14:00:00Z"
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/followers/{userId}", "Get all followers of a user", """
                                    {
                                      "userId": 101,
                                      "followers": [
                                        {
                                          "userId": 104,
                                          "username": "suborna_dev"
                                        },
                                        {
                                          "userId": 103,
                                          "username": "faizal_dev"
                                        }
                                      ],
                                      "total": 2
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/following/{userId}", "Get all users a person is following", """
                                    {
                                      "userId": 101,
                                      "following": [
                                        {
                                          "userId": 102,
                                          "username": "ribhu_dev"
                                        },
                                        {
                                          "userId": 105,
                                          "username": "dibodarshi_dev"
                                        }
                                      ],
                                      "total": 2
                                    }
                                    """)
                    )
            ));

            members.add(new Member(
                    5,
                    "Dibyadarshi Maity",
                    "maitydibyadarshi2022@gmail.com",
                    "Notifications & Search",
                    "/images/dibodarshi.jpg",
                    List.of(
                            new ApiEndpoint("GET", "/api/notifications/{userId}", "Get all notifications for a user", """
                                    {
                                      "userId": 105,
                                      "notifications": [
                                        {
                                          "id": 601,
                                          "type": "LIKE",
                                          "message": "ribhu_dev liked your post",
                                          "read": false
                                        },
                                        {
                                          "id": 602,
                                          "type": "FOLLOW",
                                          "message": "subham_dev started following you",
                                          "read": false
                                        }
                                      ],
                                      "unread": 2
                                    }
                                    """),
                            new ApiEndpoint("PUT", "/api/notifications/read", "Mark notifications as read", """
                                    {
                                      "userId": 105,
                                      "status": "all notifications marked as read",
                                      "updatedCount": 2
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/search/users?q=", "Search users by keyword", """
                                    {
                                      "query": "sub",
                                      "results": [
                                        {
                                          "userId": 101,
                                          "username": "subham_dev"
                                        },
                                        {
                                          "userId": 104,
                                          "username": "suborna_dev"
                                        }
                                      ],
                                      "total": 2
                                    }
                                    """),
                            new ApiEndpoint("GET", "/api/search/posts?q=", "Search posts by keyword", """
                                    {
                                      "query": "deploy",
                                      "results": [
                                        {
                                          "postId": 501,
                                          "content": "Just deployed a new feature!",
                                          "author": "ribhu_dev"
                                        }
                                      ],
                                      "total": 1
                                    }
                                    """)
                    )
            ));
        }

        public List<Member> getAllMembers() {
            return List.copyOf(members);
        }

        public Member getMemberById(int id) {
            return members.stream()
                    .filter(member -> member.getId() == id)
                    .findFirst()
                    .orElse(null);
        }
    }
}