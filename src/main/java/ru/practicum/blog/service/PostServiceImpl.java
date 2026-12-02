package ru.practicum.blog.service;

import org.springframework.stereotype.Service;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.mapper.PostMapper;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.repository.PostRepository;
import ru.practicum.blog.repository.PostSearchDao;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostSearchDao postSearchDao;
    private final PostMapper postMapper;

    public PostServiceImpl(PostRepository postRepository, PostSearchDao postSearchDao, PostMapper postMapper) {
        this.postRepository = postRepository;
        this.postSearchDao = postSearchDao;
        this.postMapper = postMapper;
    }

    @Override
    public PostsResponseDto getPosts(String search, Integer pageNumber, Integer pageSize) {
        return null;
    }

    @Override
    public PostDto getPost(Long id) {
        return null;
    }

    @Override
    public PostDto createPost(PostCreateDto postDto) {
        Post entity = postMapper.toEntity(postDto);
        Post saved = postRepository.save(entity);
        return postMapper.toDto(saved);
    }

    @Override
    public PostDto updatePost(PostUpdateDto postDto, Long id) {
        return null;
    }
}
