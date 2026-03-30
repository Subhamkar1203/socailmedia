package com.socialmedia.service;

import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.entity.Like;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.LikeAlreadyExistsException;
import com.socialmedia.exception.LikeNotFoundException;
import com.socialmedia.repository.LikeRepository;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.LikeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LikeServiceTest {

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PostsRepository postsRepository;

    @InjectMocks
    private LikeServiceImpl likeService;

    // Helper methods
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

    private Like createLike(User user, Posts post) {
        Like like = new Like();
        like.setLikeId(1);
        like.setUser(user);
        like.setPost(post);
        return like;
    }


    @Test
    public void testLikePostSuccess() {
        User user = createUser();
        Posts post = createPost();

        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1))
                .thenReturn(false);
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));
        when(postsRepository.findById(1))
                .thenReturn(Optional.of(post));
        when(likeRepository.findMaxLikeId())
                .thenReturn(100);
        when(likeRepository.save(any()))
                .thenReturn(createLike(user, post));
        when(likeRepository.countByPostPostID(1))
                .thenReturn(1L);

        LikeRequestDTO request = new LikeRequestDTO();
        request.setUserId(1);
        request.setPostId(1);

        LikeResponseDTO result = likeService.likePost(request);

        assertNotNull(result);
        assertTrue(result.isLiked());
        assertEquals("Liked", result.getMessage());
    }


    @Test
    public void testLikePostAlreadyExists() {
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1))
                .thenReturn(true);

        LikeRequestDTO request = new LikeRequestDTO();
        request.setUserId(1);
        request.setPostId(1);

        assertThrows(LikeAlreadyExistsException.class,
                () -> likeService.likePost(request));
    }


    @Test
    public void testUnlikePostSuccess() {
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1))
                .thenReturn(true);
        when(likeRepository.countByPostPostID(1))
                .thenReturn(0L);

        LikeResponseDTO result = likeService.unlikePost(1, 1);

        assertNotNull(result);
        assertFalse(result.isLiked());
        assertEquals("Unliked", result.getMessage());
    }


    @Test
    public void testUnlikePostNotFound() {
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1))
                .thenReturn(false);

        assertThrows(LikeNotFoundException.class,
                () -> likeService.unlikePost(1, 1));
    }


    @Test
    public void testGetLikeCount() {
        when(likeRepository.countByPostPostID(1))
                .thenReturn(5L);

        LikeResponseDTO result = likeService.getLikeCount(1);

        assertNotNull(result);
        assertEquals(5L, result.getLikeCount());
        assertEquals("Count fetched", result.getMessage());
    }


    @Test
    public void testCheckLikeExists() {
        User user = createUser();
        Posts post = createPost();
        Like like = createLike(user, post);

        when(likeRepository.findByUserUserIDAndPostPostID(1, 1))
                .thenReturn(Optional.of(like));
        when(likeRepository.countByPostPostID(1))
                .thenReturn(3L);

        LikeResponseDTO result = likeService.checkLike(1, 1);

        assertNotNull(result);
        assertTrue(result.isLiked());
        assertEquals("Liked", result.getMessage());
    }


    @Test
    public void testCheckLikeNotExists() {
        when(likeRepository.findByUserUserIDAndPostPostID(1, 1))
                .thenReturn(Optional.empty());
        when(likeRepository.countByPostPostID(1))
                .thenReturn(0L);

        LikeResponseDTO result = likeService.checkLike(1, 1);

        assertNotNull(result);
        assertFalse(result.isLiked());
        assertEquals("Not liked", result.getMessage());
    }


    @Test
    public void testGetAllLikes() {
        User user = createUser();
        Posts post = createPost();
        Like like = createLike(user, post);

        when(likeRepository.findAll())
                .thenReturn(List.of(like));

        List<Like> result = likeService.getAllLikes();

        assertNotNull(result);
        assertEquals(1, result.size());
    }


    @Test
    public void testGetLikeByIdFound() {
        User user = createUser();
        Posts post = createPost();
        Like like = createLike(user, post);

        when(likeRepository.findById(1))
                .thenReturn(Optional.of(like));

        Like result = likeService.getLikeById(1);

        assertNotNull(result);
        assertEquals(1, result.getLikeId());
    }


    @Test
    public void testGetLikeByIdNotFound() {
        when(likeRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(LikeNotFoundException.class,
                () -> likeService.getLikeById(99));
    }


    @Test
    public void testDeleteLikeByIdSuccess() {
        when(likeRepository.existsById(1))
                .thenReturn(true);

        assertDoesNotThrow(() -> likeService.deleteLikeById(1));
        verify(likeRepository, times(1)).deleteById(1);
    }


    @Test
    public void testDeleteLikeByIdNotFound() {
        when(likeRepository.existsById(99))
                .thenReturn(false);

        assertThrows(LikeNotFoundException.class,
                () -> likeService.deleteLikeById(99));
    }


    @Test
    public void testGetTotalLikes() {
        when(likeRepository.count())
                .thenReturn(10L);

        long result = likeService.getTotalLikes();
        assertEquals(10L, result);
    }


    @Test
    public void testGetUsersWhoLikedPost() {
        User user = createUser();
        Posts post = createPost();
        Like like = createLike(user, post);

        when(likeRepository.findByPostPostID(1))
                .thenReturn(List.of(like));

        List<Integer> result = likeService.getUsersWhoLikedPost(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0));
    }


    @Test
    public void testGetPostsLikedByUser() {
        User user = createUser();
        Posts post = createPost();
        Like like = createLike(user, post);

        when(likeRepository.findByUserUserID(1))
                .thenReturn(List.of(like));

        List<Integer> result = likeService.getPostsLikedByUser(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0));
    }
}