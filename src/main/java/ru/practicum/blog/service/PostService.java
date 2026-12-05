package ru.practicum.blog.service;

import org.springframework.web.multipart.MultipartFile;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;

import java.io.IOException;

public interface PostService {

    PostsResponseDto getPosts(String search, Integer pageNumber, Integer pageSize);

    PostDto getPost(Long id);

    PostDto createPost(PostCreateDto postDto);

    PostDto updatePost(PostUpdateDto postDto, Long id);

    void deletePost(Long id);

    void updatePostImage(MultipartFile image, Long id) throws IOException;

    byte[] getImage(Long id);

    Integer addLikes(Long id);
}
