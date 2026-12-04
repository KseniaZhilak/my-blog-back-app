package ru.practicum.blog.service;

import ru.practicum.blog.dto.post.CommentDto;

import java.util.List;

public interface CommentService {

    List<CommentDto> getComments(Long postId);

    void deleteComment(Long postId, Long id);
}
