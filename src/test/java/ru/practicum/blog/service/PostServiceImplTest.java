package ru.practicum.blog.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.practicum.blog.config.AppTestConfig;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.exceptions.BadRequestException;
import ru.practicum.blog.exceptions.NotFoundException;
import ru.practicum.blog.mapper.PostMapper;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.model.PostUpdate;
import ru.practicum.blog.model.Tag;
import ru.practicum.blog.repository.CommentRepository;
import ru.practicum.blog.repository.PostRepository;
import ru.practicum.blog.repository.PostUpdateRepository;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AppTestConfig.class)
class PostServiceImplTest {

    @Autowired
    PostRepository postRepository;
    @Autowired
    PostUpdateRepository postUpdateRepository;
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    PostMapper postMapper;

    @Autowired
    PostServiceImpl postService;

    @BeforeEach
    void resetMocks() {
        reset(postRepository, commentRepository, postMapper);
    }

    @Test
    void getPosts_parsesSearchAndBuildsResponse() {
        Post post1 = new Post(1L, "Hello", "Text 1", 0, Set.of());
        Post post2 = new Post(2L, "World", "Text 2", 0, Set.of());
        when(postRepository.search("hello world", List.of("java", "spring"), 1, 10))
                .thenReturn(List.of(post1, post2));
        when(postRepository.countComments(List.of(1L, 2L))).thenReturn(Map.of(1L, 3));
        when(postRepository.count("hello world", List.of("java", "spring"))).thenReturn(25);

        PostDto dto1 = new PostDto(1L, "Hello", "Text 1", List.of(), 0, 3);
        PostDto dto2 = new PostDto(2L, "World", "Text 2", List.of(), 0, 0);
        when(postMapper.toShortDto(post1, 3)).thenReturn(dto1);
        when(postMapper.toShortDto(post2, 0)).thenReturn(dto2);

        PostsResponseDto response = new PostsResponseDto();
        when(postMapper.toPostsResponseDto(List.of(dto1, dto2), false, true, 3)).thenReturn(response);

        PostsResponseDto result = postService.getPosts("hello world #java #spring", 1, 10);

        assertSame(response, result);

        verify(postMapper).toShortDto(post2, 0);
        verify(postMapper).toPostsResponseDto(List.of(dto1, dto2), false, true, 3);
    }

    @Test
    void getPosts_lastPage_hasPrevTrueHasNextFalse() {
        when(postRepository.search("", List.of(), 3, 10)).thenReturn(List.of());
        when(postRepository.countComments(List.of())).thenReturn(Map.of());
        when(postRepository.count("", List.of())).thenReturn(25);

        postService.getPosts("", 3, 10);

        verify(postMapper).toPostsResponseDto(List.of(), true, false, 3);
    }

    @Test
    void getPosts_whenPageNumberLessThanOne_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> postService.getPosts("", 0, 10));

        verifyNoInteractions(postRepository, postMapper);
    }

    @Test
    void getPosts_whenPageSizeLessThanOne_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> postService.getPosts("", 1, 0));

        verifyNoInteractions(postRepository, postMapper);
    }

    @Test
    void getPost_whenExists_returnsDtoWithCommentsCount() {
        Post post = new Post(1L, "Title", "Text", 1, Set.of(new Tag("tag")));
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.countByPostId(1L)).thenReturn(4L);

        PostDto dto = new PostDto(1L, "Title", "Text", List.of("tag"), 1, 4);
        when(postMapper.toDto(post, 4)).thenReturn(dto);

        PostDto result = postService.getPost(1L);

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals("Title", result.getTitle()),
                () -> assertEquals("Text", result.getText()),
                () -> assertEquals(1, result.getLikesCount()),
                () -> assertEquals(4, result.getCommentsCount()),
                () -> assertEquals(List.of("tag"), result.getTags())
        );

        verify(postRepository).findById(1L);
        verify(commentRepository).countByPostId(1L);
        verifyNoMoreInteractions(postRepository, commentRepository);
    }

    @Test
    void getPost_whenNotFound_throwsNotFound() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> postService.getPost(99L));

        verifyNoInteractions(commentRepository, postMapper);
    }

    @Test
    void createPost_savesEntityAndReturnsDtoWithZeroComments() {
        PostCreateDto createDto = new PostCreateDto();
        createDto.setTitle("Title");
        createDto.setText("Some long text");
        createDto.setTags(List.of("tag"));

        Post entity = new Post(null, "Title", "Some long text", 0, Set.of(new Tag("tag")));
        Post saved = new Post(5L, "Title", "Some long text", 0, Set.of(new Tag("tag")));
        PostDto dto = new PostDto(5L, "Title", "Some long text", List.of("tag"), 0, 0);

        when(postMapper.toEntity(createDto)).thenReturn(entity);
        when(postRepository.save(entity)).thenReturn(saved);
        when(postMapper.toDto(saved, 0)).thenReturn(dto);

        PostDto result = postService.createPost(createDto);

        assertSame(dto, result);
        verify(postRepository).save(entity);
        verify(postMapper).toDto(saved, 0);
        verifyNoInteractions(commentRepository);
    }

    @Test
    void updatePost_whenExists_updatesAndReturnsDto() {
        PostUpdateDto updateDto = updateDto(1L);
        PostUpdate entity = new PostUpdate(1L, "Old", "Old text", Set.of());
        Post entityWithLike = new Post(1L, "Old", "Old text", 2, Set.of());
        PostDto dto = new PostDto(1L, "New", "New text here", List.of("tag"), 2, 3);

        when(postUpdateRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(commentRepository.countByPostId(1L)).thenReturn(3L);
        when(postMapper.toDto(entityWithLike, 3)).thenReturn(dto);
        when(postRepository.findById(1L)).thenReturn(Optional.of(entityWithLike));

        PostDto result = postService.updatePost(updateDto, 1L);

        assertSame(dto, result);
        verify(postMapper).updatePost(updateDto, entity);
        verify(postUpdateRepository).save(entity);
        verify(commentRepository).countByPostId(1L);
    }

    @Test
    void updatePost_whenIdsDontMatch_throwsBadRequest() {
        PostUpdateDto updateDto = updateDto(2L);

        assertThrows(BadRequestException.class, () -> postService.updatePost(updateDto, 1L));

        verifyNoInteractions(postRepository, commentRepository, postMapper);
    }

    @Test
    void updatePost_whenNotFound_throwsNotFound() {
        PostUpdateDto updateDto = updateDto(99L);
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> postService.updatePost(updateDto, 99L));

        verify(postRepository, never()).save(any());
        verifyNoInteractions(postMapper, commentRepository);
    }

    @Test
    void deletePost_whenExists_deletes() {
        when(postRepository.existsById(1L)).thenReturn(true);

        postService.deletePost(1L);

        verify(postRepository).deleteById(1L);
    }

    @Test
    void deletePost_whenNotFound_throwsNotFound() {
        when(postRepository.existsById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> postService.deletePost(99L));

        verify(postRepository, never()).deleteById(anyLong());
    }

    @Test
    void updatePostImage_whenPostExists_updatesImage() throws IOException {
        byte[] bytes = {1, 2, 3};
        MockMultipartFile image = new MockMultipartFile("image", "img.png", "image/png", bytes);
        when(postRepository.updateImage(1L, bytes)).thenReturn(1);

        postService.updatePostImage(image, 1L);

        verify(postRepository).updateImage(1L, bytes);
    }

    @Test
    void updatePostImage_whenImageEmpty_throwsBadRequest() {
        MockMultipartFile image = new MockMultipartFile("image", new byte[0]);

        assertThrows(BadRequestException.class, () -> postService.updatePostImage(image, 1L));

        verifyNoInteractions(postRepository);
    }

    @Test
    void updatePostImage_whenPostNotFound_throwsNotFound() {
        byte[] bytes = {1, 2, 3};
        MockMultipartFile image = new MockMultipartFile("image", bytes);
        when(postRepository.updateImage(99L, bytes)).thenReturn(0);

        assertThrows(NotFoundException.class, () -> postService.updatePostImage(image, 99L));
    }

    @Test
    void getImage_whenPostExists_returnsBytes() {
        byte[] bytes = {1, 2, 3};
        when(postRepository.existsById(1L)).thenReturn(true);
        when(postRepository.getImage(1L)).thenReturn(bytes);

        byte[] result = postService.getImage(1L);

        assertArrayEquals(bytes, result);
    }

    @Test
    void getImage_whenPostNotFound_throwsNotFound() {
        when(postRepository.existsById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> postService.getImage(99L));

        verify(postRepository, never()).getImage(anyLong());
    }

    @Test
    void addLikes_whenPostExists_returnsUpdatedLikesCount() {
        when(postRepository.updateLikes(1L)).thenReturn(6);

        Integer likes = postService.addLikes(1L);

        assertEquals(6, likes);
        verify(postRepository).updateLikes(1L);
    }

    @Test
    void addLikes_whenPostNotFound_throwsNotFound() {
        when(postRepository.updateLikes(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> postService.addLikes(99L));

        verify(postRepository).updateLikes(99L);
    }

    private PostUpdateDto updateDto(Long id) {
        PostUpdateDto dto = new PostUpdateDto();
        dto.setId(id);
        dto.setTitle("New");
        dto.setText("New text here");
        dto.setTags(List.of("tag"));
        return dto;
    }
}
