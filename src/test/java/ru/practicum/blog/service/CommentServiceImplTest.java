package ru.practicum.blog.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.practicum.blog.config.AppTestConfig;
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
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AppTestConfig.class)
class CommentServiceImplTest {

    @Autowired
    PostRepository postRepository;
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    CommentMapper commentMapper;

    @Autowired
    CommentServiceImpl commentService;

    @BeforeEach
    void resetMocks() {
        reset(commentRepository, commentMapper, postRepository);
    }

    @Test
    void getComments_whenPostExists_returnsMappedComments() {
        Comment comment1 = new Comment(1L, 10L, "First comment");
        Comment comment2 = new Comment(2L, 10L, "Second comment");
        CommentDto dto1 = commentDto(1L, 10L, "First comment");
        CommentDto dto2 = commentDto(2L, 10L, "Second comment");

        when(postRepository.existsById(10L)).thenReturn(true);
        when(commentRepository.findByPostId(10L)).thenReturn(List.of(comment1, comment2));
        when(commentMapper.toDto(comment1)).thenReturn(dto1);
        when(commentMapper.toDto(comment2)).thenReturn(dto2);

        List<CommentDto> result = commentService.getComments(10L);

        assertEquals(List.of(dto1, dto2), result);
        verify(commentRepository).findByPostId(10L);
    }

    @Test
    void getComments_whenPostHasNoComments_returnsEmptyList() {
        when(postRepository.existsById(10L)).thenReturn(true);
        when(commentRepository.findByPostId(10L)).thenReturn(List.of());

        List<CommentDto> result = commentService.getComments(10L);

        assertTrue(result.isEmpty());
        verifyNoInteractions(commentMapper);
    }

    @Test
    void getComments_whenPostNotFound_throwsNotFound() {
        when(postRepository.existsById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> commentService.getComments(99L));

        verifyNoInteractions(commentRepository, commentMapper);
    }

    @Test
    void getComment_whenExists_returnsDto() {
        Comment comment = new Comment(1L, 10L, "Comment text");
        CommentDto dto = commentDto(1L, 10L, "Comment text");

        when(commentRepository.findByPostIdAndId(10L, 1L)).thenReturn(Optional.of(comment));
        when(commentMapper.toDto(comment)).thenReturn(dto);

        CommentDto result = commentService.getComment(10L, 1L);

        assertSame(dto, result);
        verify(commentRepository).findByPostIdAndId(10L, 1L);
    }

    @Test
    void getComment_whenNotFound_throwsNotFound() {
        when(commentRepository.findByPostIdAndId(10L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> commentService.getComment(10L, 99L));

        verifyNoInteractions(commentMapper);
    }

    @Test
    void deleteComment_whenExists_deletes() {
        Comment comment = new Comment(1L, 10L, "Comment text");
        when(commentRepository.findByPostIdAndId(10L, 1L)).thenReturn(Optional.of(comment));

        commentService.deleteComment(10L, 1L);

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_whenNotFound_throwsNotFound() {
        when(commentRepository.findByPostIdAndId(10L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> commentService.deleteComment(10L, 99L));

        verify(commentRepository, never()).delete(any());
    }

    @Test
    void updateComment_whenExists_updatesAndReturnsDto() {
        CommentUpdateDto updateDto = new CommentUpdateDto();
        updateDto.setText("Updated comment text");
        Comment comment = new Comment(1L, 10L, "Old comment text");
        Comment saved = new Comment(1L, 10L, "Updated comment text");
        CommentDto dto = commentDto(1L, 10L, "Updated comment text");

        when(postRepository.existsById(10L)).thenReturn(true);
        when(commentRepository.findByPostIdAndId(10L, 1L)).thenReturn(Optional.of(comment));
        when(commentRepository.save(comment)).thenReturn(saved);
        when(commentMapper.toDto(saved)).thenReturn(dto);

        CommentDto result = commentService.updateComment(10L, 1L, updateDto);

        assertSame(dto, result);
        verify(commentMapper).updateComment(updateDto, comment);
        verify(commentRepository).save(comment);
    }

    @Test
    void updateComment_whenCommentNotFound_throwsNotFound() {
        CommentUpdateDto updateDto = new CommentUpdateDto();
        updateDto.setText("Updated comment text");
        when(postRepository.existsById(10L)).thenReturn(true);
        when(commentRepository.findByPostIdAndId(10L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> commentService.updateComment(10L, 99L, updateDto));

        verify(commentRepository, never()).save(any());
        verifyNoInteractions(commentMapper);
    }

    @Test
    void updateComment_whenCommentBelongsToAnotherPost_throwsNotFound() {
        CommentUpdateDto updateDto = new CommentUpdateDto();
        updateDto.setText("Updated comment text");
        when(postRepository.existsById(10L)).thenReturn(true);
        when(commentRepository.findByPostIdAndId(10L, 3L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> commentService.updateComment(10L, 3L, updateDto));

        verify(commentRepository, never()).findById(any());
        verify(commentRepository, never()).save(any());
        verifyNoInteractions(commentMapper);
    }

    @Test
    void createComment_whenPostExists_setsPostIdAndSaves() {
        CommentCreateDto createDto = new CommentCreateDto();
        createDto.setText("New comment text");
        Post post = new Post(10L, "Title", "Text", 0, Set.of());
        Comment entity = new Comment(null, null, "New comment text");
        Comment saved = new Comment(1L, 10L, "New comment text");
        CommentDto dto = commentDto(1L, 10L, "New comment text");

        when(postRepository.findById(10L)).thenReturn(Optional.of(post));
        when(commentMapper.toEntity(createDto)).thenReturn(entity);
        when(commentRepository.save(entity)).thenReturn(saved);
        when(commentMapper.toDto(saved)).thenReturn(dto);

        CommentDto result = commentService.createComment(10L, createDto);

        assertSame(dto, result);
        assertEquals(10L, entity.getPostId());
        verify(commentRepository).save(entity);
    }

    @Test
    void createComment_whenPostNotFound_throwsNotFound() {
        CommentCreateDto createDto = new CommentCreateDto();
        createDto.setText("New comment text");
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> commentService.createComment(99L, createDto));

        verifyNoInteractions(commentRepository, commentMapper);
    }

    private CommentDto commentDto(Long id, Long postId, String text) {
        CommentDto dto = new CommentDto();
        dto.setId(id);
        dto.setPostId(postId);
        dto.setText(text);
        return dto;
    }
}
