package ru.practicum.blog.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.service.PostService;

import java.io.IOException;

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
            @RequestParam(defaultValue = "1") @Min(1) long pageNumber,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) long pageSize) {
        return postService.getPosts(search, pageNumber, pageSize);
    }

    @GetMapping("/{id}")
    public PostDto getPost(@PathVariable Long id) {
        return postService.getPost(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostDto createPost(@RequestBody @Valid PostCreateDto postDto) {
        return postService.createPost(postDto);
    }

    @PutMapping("/{id}")
    public PostDto updatePost(@RequestBody @Valid PostUpdateDto postDto, @PathVariable Long id) {
        return postService.updatePost(postDto, id);
    }

    @PutMapping("/{id}/image")
    public void updatePostImage(@RequestParam("image") MultipartFile image, @PathVariable Long id) throws IOException {
        postService.updatePostImage(image, id);
    }

    @GetMapping("/{id}/image")
    public byte[] getImage(@PathVariable Long id) {
        return postService.getImage(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable Long id) {
        postService.deletePost(id);
    }

    @PostMapping("/{id}/likes")
    public Integer addLikes(@PathVariable Long id) {
        return postService.addLikes(id);
    }

}
