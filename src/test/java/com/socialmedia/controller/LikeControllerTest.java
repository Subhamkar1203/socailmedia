package com.socialmedia.controller;

import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.entity.Like;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.service.impl.LikeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LikeControllerTest {

    @Mock
    private LikeServiceImpl likeService;

    @InjectMocks
    private LikeServiceImpl likeServiceInject;


    private LikeResponseDTO createResponse(boolean liked, String message) {
        LikeResponseDTO res = new LikeResponseDTO();
        res.setLiked(liked);
        res.setMessage(message);
        res.setUserId(1);
        res.setPostId(1);
        res.setLikeCount(1L);
        return res;
    }

    private User createUser() {
        User user = new User();
        user.setUserID(1);
        user.setUsername("john");
        user.setEmail("john@gmail.com");
        return user;
    }

    private Posts createPost() {
        Posts post = new Posts();
        post.setPostID(1);
        return post;
    }

    private Like createLike() {
        Like like = new Like();
        like.setLikeId(1);
        like.setUser(createUser());
        like.setPost(createPost());
        return like;
    }


    @Test
    public void testLikePost() {
        LikeRequestDTO request = new LikeRequestDTO();
        request.setUserId(1);
        request.setPostId(1);

        LikeResponseDTO response = createResponse(true, "Liked");

        when(likeService.likePost(any()))
                .thenReturn(response);

        LikeResponseDTO result = likeService.likePost(request);

        assertNotNull(result);
        assertTrue(result.isLiked());
        assertEquals("Liked", result.getMessage());
    }


    @Test
    public void testUnlikePost() {
        LikeResponseDTO response = createResponse(false, "Unliked");

        when(likeService.unlikePost(1, 1))
                .thenReturn(response);

        LikeResponseDTO result = likeService.unlikePost(1, 1);

        assertNotNull(result);
        assertFalse(result.isLiked());
        assertEquals("Unliked", result.getMessage());
    }


    @Test
    public void testToggleLike() {
        LikeResponseDTO response = createResponse(true, "Liked");

        when(likeService.toggleLike(1, 1))
                .thenReturn(response);

        LikeResponseDTO result = likeService.toggleLike(1, 1);

        assertNotNull(result);
        assertTrue(result.isLiked());
    }


    @Test
    public void testGetLikeCount() {
        LikeResponseDTO response = new LikeResponseDTO();
        response.setPostId(1);
        response.setLikeCount(5L);
        response.setMessage("Count fetched");

        when(likeService.getLikeCount(1))
                .thenReturn(response);

        LikeResponseDTO result = likeService.getLikeCount(1);

        assertNotNull(result);
        assertEquals(5L, result.getLikeCount());
        assertEquals("Count fetched", result.getMessage());
    }


    @Test
    public void testCheckLike() {
        LikeResponseDTO response = createResponse(true, "Liked");

        when(likeService.checkLike(1, 1))
                .thenReturn(response);

        LikeResponseDTO result = likeService.checkLike(1, 1);

        assertNotNull(result);
        assertTrue(result.isLiked());
    }


    @Test
    public void testGetAllLikes() {
        Like like = createLike();

        when(likeService.getAllLikes())
                .thenReturn(List.of(like));

        List<Like> result = likeService.getAllLikes();

        assertNotNull(result);
        assertEquals(1, result.size());
    }


    @Test
    public void testGetLikeById() {
        Like like = createLike();

        when(likeService.getLikeById(1))
                .thenReturn(like);

        Like result = likeService.getLikeById(1);

        assertNotNull(result);
        assertEquals(1, result.getLikeId());
    }


    @Test
    public void testGetUsersWhoLikedPost() {
        when(likeService.getUsersWhoLikedPost(1))
                .thenReturn(List.of(1, 2, 3));

        List<Integer> result = likeService.getUsersWhoLikedPost(1);

        assertNotNull(result);
        assertEquals(3, result.size());
    }


    @Test
    public void testGetPostsLikedByUser() {
        when(likeService.getPostsLikedByUser(1))
                .thenReturn(List.of(1, 2));

        List<Integer> result = likeService.getPostsLikedByUser(1);

        assertNotNull(result);
        assertEquals(2, result.size());
    }
}
