package ru.practicum.blog.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.service.PostService;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public PostsResponseDto getPosts(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "5") Integer pageSize) {
        return postService.getPosts(search, pageNumber, pageSize);
    }

    @GetMapping("/{id}")
    public PostDto getPost(@PathVariable Long id) {
        return postService.getPost(id);
    }

    @PostMapping
    public PostDto createPost(@RequestBody @Valid PostCreateDto postDto) {
        return postService.createPost(postDto);
    }

    @PutMapping("/{id}")
    public PostDto updatePost(@RequestBody @Valid PostUpdateDto postDto, @PathVariable Long id) {
        return postService.updatePost(postDto, id);
    }
}
