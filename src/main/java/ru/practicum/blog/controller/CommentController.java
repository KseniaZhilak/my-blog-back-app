package ru.practicum.blog.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.blog.dto.comment.CommentCreateDto;
import ru.practicum.blog.dto.comment.CommentDto;
import ru.practicum.blog.dto.comment.CommentUpdateDto;
import ru.practicum.blog.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/{postId}/comments")
    public List<CommentDto> getComments(@PathVariable Long postId) {
        return commentService.getComments(postId);
    }

    @GetMapping("/{postId}/comments/{id}")
    public CommentDto getComment(@PathVariable Long postId, @PathVariable Long id) {
        return commentService.getComment(postId, id);
    }

    @DeleteMapping("/{postId}/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long postId, @PathVariable Long id) {
        commentService.deleteComment(postId, id);
    }

    @PostMapping("/{id}/comments")
    public CommentDto createComment(@PathVariable Long id, @RequestBody @Valid CommentCreateDto commentDto) {
        return commentService.createComment(id, commentDto);
    }

    @PutMapping("/{postId}/comments/{id}")
    public CommentDto updateComment(@PathVariable Long postId, @PathVariable Long id, @RequestBody @Valid CommentUpdateDto commentDto) {
        return commentService.updateComment(postId, id, commentDto);
    }

}
