package ru.practicum.blog.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.blog.dto.post.CommentCreateDto;
import ru.practicum.blog.dto.post.CommentDto;
import ru.practicum.blog.dto.post.CommentUpdateDto;
import ru.practicum.blog.exceptions.NotFoundException;
import ru.practicum.blog.mapper.CommentMapper;
import ru.practicum.blog.model.Comment;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.repository.CommentRepository;
import ru.practicum.blog.repository.PostRepository;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final CommentMapper commentMapper;

    public CommentServiceImpl(CommentRepository commentRepository,
                              PostRepository postRepository, CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.commentMapper = commentMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDto> getComments(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new NotFoundException("Post not found");
        }
        return commentRepository.findByPostId(postId).stream()
                .map(commentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteComment(Long postId, Long id) {
        Comment comment = commentRepository.findByPostIdAndId(postId, id)
                .orElseThrow(() -> new NotFoundException("Comment not found"));
        commentRepository.delete(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public CommentDto getComment(Long postId, Long id) {
        Comment comment = commentRepository.findByPostIdAndId(postId, id)
                .orElseThrow(() -> new NotFoundException("Comment not found"));
        return commentMapper.toDto(comment);
    }

    @Override
    @Transactional
    public CommentDto updateComment(Long postId, Long id, CommentUpdateDto commentDto) {
        if (!postRepository.existsById(postId)) {
            throw new NotFoundException("Post not found");
        }
        Comment comment = commentRepository.findById(id).orElseThrow(() -> new NotFoundException("Comment not found"));
        commentMapper.updateComment(commentDto, comment);
        Comment saved = commentRepository.save(comment);
        return commentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public CommentDto createComment(Long postId, CommentCreateDto commentDto) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new NotFoundException("Post not found"));
        Comment entity = commentMapper.toEntity(commentDto);
        entity.setPostId(post.getId());
        Comment saved = commentRepository.save(entity);
        return commentMapper.toDto(saved);
    }

}
