package com.socialmedia.service;


import com.socialmedia.dto.CommentRequestDTO;
import com.socialmedia.dto.CommentResponseDTO;
import java.util.List;

public interface CommentService {
    CommentResponseDTO addComment(CommentRequestDTO requestDTO);
    List<CommentResponseDTO> getCommentsByPost(Integer postId);
    List<CommentResponseDTO> getAllComments();
}