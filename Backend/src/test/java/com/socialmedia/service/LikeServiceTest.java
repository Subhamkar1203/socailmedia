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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LikeServiceTest {

    @Mock private LikeRepository likeRepository;
    @Mock private UserRepository userRepository;
    @Mock private PostsRepository postsRepository;
    @InjectMocks private LikeServiceImpl likeService;

    private User makeUser() {
        User user = new User();
        user.setUserID(1);
        user.setUsername("john");
        user.setEmail("john@gmail.com");
        return user;
    }

    private Posts makePost() {
        Posts post = new Posts();
        post.setPostID(1);
        return post;
    }

    private Like makeLike() {
        Like like = new Like();
        like.setLikeId(1);
        like.setUser(makeUser());
        like.setPost(makePost());
        return like;
    }

    @Test
    public void testLikePostSuccess() {
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1)).thenReturn(false);
        when(userRepository.findById(1)).thenReturn(Optional.of(makeUser()));
        when(postsRepository.findById(1)).thenReturn(Optional.of(makePost()));
        when(likeRepository.findMaxLikeId()).thenReturn(100);
        when(likeRepository.save(any())).thenReturn(makeLike());
        when(likeRepository.countByPostPostID(1)).thenReturn(1L);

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
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1)).thenReturn(true);

        LikeRequestDTO request = new LikeRequestDTO();
        request.setUserId(1);
        request.setPostId(1);

        boolean threw = false;
        try { likeService.likePost(request); } catch (LikeAlreadyExistsException e) { threw = true; }
        assertTrue(threw);
    }

    @Test
    public void testUnlikePostSuccess() {
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1)).thenReturn(true);
        when(likeRepository.countByPostPostID(1)).thenReturn(0L);

        LikeResponseDTO result = likeService.unlikePost(1, 1);
        assertNotNull(result);
        assertFalse(result.isLiked());
        assertEquals("Unliked", result.getMessage());
    }

    @Test
    public void testUnlikePostNotFound() {
        when(likeRepository.existsByUserUserIDAndPostPostID(1, 1)).thenReturn(false);

        boolean threw = false;
        try { likeService.unlikePost(1, 1); } catch (LikeNotFoundException e) { threw = true; }
        assertTrue(threw);
    }

    @Test
    public void testGetLikeCount() {
        when(likeRepository.countByPostPostID(1)).thenReturn(5L);

        LikeResponseDTO result = likeService.getLikeCount(1);
        assertNotNull(result);
        assertEquals(5L, result.getLikeCount());
        assertEquals("Count fetched", result.getMessage());
    }

    @Test
    public void testCheckLikeExists() {
        when(likeRepository.findByUserUserIDAndPostPostID(1, 1)).thenReturn(Optional.of(makeLike()));
        when(likeRepository.countByPostPostID(1)).thenReturn(3L);

        LikeResponseDTO result = likeService.checkLike(1, 1);
        assertNotNull(result);
        assertTrue(result.isLiked());
        assertEquals("Liked", result.getMessage());
    }

    @Test
    public void testCheckLikeNotExists() {
        when(likeRepository.findByUserUserIDAndPostPostID(1, 1)).thenReturn(Optional.empty());
        when(likeRepository.countByPostPostID(1)).thenReturn(0L);

        LikeResponseDTO result = likeService.checkLike(1, 1);
        assertNotNull(result);
        assertFalse(result.isLiked());
        assertEquals("Not liked", result.getMessage());
    }

    @Test
    public void testGetAllLikes() {
        List<Like> likeList = new ArrayList<>();
        likeList.add(makeLike());
        when(likeRepository.findAll()).thenReturn(likeList);

        List<Like> result = likeService.getAllLikes();
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetLikeByIdFound() {
        when(likeRepository.findById(1)).thenReturn(Optional.of(makeLike()));

        Like result = likeService.getLikeById(1);
        assertNotNull(result);
        assertEquals(1, result.getLikeId());
    }

    @Test
    public void testGetLikeByIdNotFound() {
        when(likeRepository.findById(99)).thenReturn(Optional.empty());

        boolean threw = false;
        try { likeService.getLikeById(99); } catch (LikeNotFoundException e) { threw = true; }
        assertTrue(threw);
    }

    @Test
    public void testDeleteLikeByIdSuccess() {
        when(likeRepository.existsById(1)).thenReturn(true);
        likeService.deleteLikeById(1);
        verify(likeRepository, times(1)).deleteById(1);
    }

    @Test
    public void testDeleteLikeByIdNotFound() {
        when(likeRepository.existsById(99)).thenReturn(false);

        boolean threw = false;
        try { likeService.deleteLikeById(99); } catch (LikeNotFoundException e) { threw = true; }
        assertTrue(threw);
    }

    @Test
    public void testGetTotalLikes() {
        when(likeRepository.count()).thenReturn(10L);
        assertEquals(10L, likeService.getTotalLikes());
    }

    @Test
    public void testGetUsersWhoLikedPost() {
        List<Like> likeList = new ArrayList<>();
        likeList.add(makeLike());
        when(likeRepository.findByPostPostID(1)).thenReturn(likeList);

        List<Integer> result = likeService.getUsersWhoLikedPost(1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0));
    }

    @Test
    public void testGetPostsLikedByUser() {
        List<Like> likeList = new ArrayList<>();
        likeList.add(makeLike());
        when(likeRepository.findByUserUserID(1)).thenReturn(likeList);

        List<Integer> result = likeService.getPostsLikedByUser(1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0));
    }
}