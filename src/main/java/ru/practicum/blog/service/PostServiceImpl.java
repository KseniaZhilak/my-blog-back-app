package ru.practicum.blog.service;

import io.micrometer.common.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.exceptions.BadRequestException;
import ru.practicum.blog.exceptions.NotFoundException;
import ru.practicum.blog.mapper.PostMapper;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.model.PostUpdate;
import ru.practicum.blog.repository.CommentRepository;
import ru.practicum.blog.repository.PostRepository;
import ru.practicum.blog.repository.PostUpdateRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostUpdateRepository postUpdateRepository;
    private final PostMapper postMapper;

    public PostServiceImpl(PostRepository postRepository,
                           CommentRepository commentRepository, PostUpdateRepository postUpdateRepository, PostMapper postMapper) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postUpdateRepository = postUpdateRepository;
        this.postMapper = postMapper;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PostsResponseDto getPosts(String search, long pageNumber, long pageSize) {
        if (pageNumber < 1 || pageSize < 1) {
            throw new BadRequestException("pageNumber and pageSize must be >= 1");
        }
        String parsedTitle = getSearchQuery(search);
        List<String> parsedTags = getTags(search);
        List<Post> longList = postRepository.search(parsedTitle, parsedTags, pageNumber, pageSize);

        List<Long> ids = longList.stream().map(Post::getId).toList();
        Map<Long, Integer> countComments = postRepository.countComments(ids);
        List<PostDto> dtoList = longList.stream().map(
                post -> postMapper.toShortDto(post, countComments.getOrDefault(post.getId(), 0))
        ).toList();

        long lastPage = Math.toIntExact(Math.ceilDiv(postRepository.count(parsedTitle, parsedTags), pageSize));
        return postMapper.toPostsResponseDto(dtoList, pageNumber > 1, pageNumber < lastPage, lastPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PostDto getPost(Long id) {
        Post entity = postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post not found"));
        return toDtoWithCommentsCount(entity);
    }

    @Override
    @Transactional
    public PostDto createPost(PostCreateDto postDto) {
        Post entity = postMapper.toEntity(postDto);
        Post saved = postRepository.save(entity);
        return postMapper.toDto(saved, 0);
    }

    @Override
    @Transactional
    public PostDto updatePost(PostUpdateDto postDto, Long id) {
        if (!id.equals(postDto.getId())) {
            throw new BadRequestException("Id in path and body don't match");
        }
        PostUpdate entity = postUpdateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Post not found"));
        postMapper.updatePost(postDto, entity);
        postUpdateRepository.save(entity);
        return getPost(entity.getId());
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new NotFoundException("Post not found");
        }
        postRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void updatePostImage(MultipartFile image, Long id) throws IOException {
        if (image.isEmpty()) {
            throw new BadRequestException("Image is empty");
        }
        int updateImage = postRepository.updateImage(id, image.getBytes());
        if (updateImage == 0) {
            throw new NotFoundException("Post not found");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getImage(Long id) {
        if (!postRepository.existsById(id)) {
            throw new NotFoundException("Post not found");
        }
        return postRepository.getImage(id);
    }

    @Override
    @Transactional
    public Integer addLikes(Long id) {
        Integer updateLikes = postRepository.updateLikes(id);
        if (updateLikes == null) {
            throw new NotFoundException("Post not found");
        }
        return updateLikes;
    }

    private PostDto toDtoWithCommentsCount(Post post) {
        int commentsCount = Math.toIntExact(commentRepository.countByPostId(post.getId()));
        return postMapper.toDto(post, commentsCount);
    }

    private String getSearchQuery(String search) {
        return Arrays.stream(search.split("\\s+"))
                .filter(e -> !e.startsWith("#"))
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(" "));
    }

    private List<String> getTags(String tags) {
        return Arrays.stream(tags.split(" "))
                .filter(e -> e.length() > 1)
                .filter(e -> e.startsWith("#"))
                .map(e -> e.substring(1))
                .distinct()
                .toList();
    }

}
