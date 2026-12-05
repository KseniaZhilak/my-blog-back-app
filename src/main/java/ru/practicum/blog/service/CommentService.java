package ru.practicum.blog.service;

import ru.practicum.blog.dto.post.CommentCreateDto;
import ru.practicum.blog.dto.post.CommentDto;
import ru.practicum.blog.dto.post.CommentUpdateDto;

import java.util.List;

public interface CommentService {

    List<CommentDto> getComments(Long postId);

    void deleteComment(Long postId, Long id);

    CommentDto getComment(Long postId, Long id);

    CommentDto updateComment(Long postId, Long id, CommentUpdateDto commentDto);

    CommentDto createComment(Long postId, CommentCreateDto commentDto);
}
