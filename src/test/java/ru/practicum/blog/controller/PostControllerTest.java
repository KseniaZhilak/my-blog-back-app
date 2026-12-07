package ru.practicum.blog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.practicum.blog.config.WebTestConfig;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.exceptions.BadRequestException;
import ru.practicum.blog.exceptions.NotFoundException;
import ru.practicum.blog.service.PostService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = WebTestConfig.class)
@WebAppConfiguration
class PostControllerTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private PostService postService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        reset(postService);
    }

    @Test
    void getPosts_passesParamsAndReturnsJson() throws Exception {
        PostsResponseDto response = new PostsResponseDto();
        response.setPosts(List.of(new PostDto(1L, "Title", "Text", List.of("tag"), 1, 4)));
        response.setHasPrev(false);
        response.setHasNext(true);
        response.setLastPage(3);
        when(postService.getPosts("java", 1, 10)).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts")
                        .param("search", "java")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.posts.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.posts[0].id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.hasPrev").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.hasNext").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("$.lastPage").value(3));

        verify(postService).getPosts("java", 1, 10);
    }

    @Test
    void getPosts_withoutParams_usesDefaults() throws Exception {
        when(postService.getPosts("", 1, 5)).thenReturn(new PostsResponseDto());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts"))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(postService).getPosts("", 1, 5);
    }

    @Test
    void getPosts_whenServiceThrowsBadRequest_returns400() throws Exception {
        when(postService.getPosts("", 0, 5)).thenThrow(new BadRequestException("pageNumber and pageSize must be >= 1"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts").param("pageNumber", "0"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void getPosts_whenLimitServiceThrowsBadRequest_returns400() throws Exception {
        when(postService.getPosts("", 1, 105)).thenThrow(new BadRequestException("pageSize must be <= 100"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts").param("pageSize", "105"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void getPost_returns200AndJson() throws Exception {
        PostDto dto = new PostDto(1L, "Title", "Text", List.of("tag"), 1, 4);
        when(postService.getPost(1L)).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Title"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.text").value("Text"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.tags[0]").value("tag"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.likesCount").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.commentsCount").value(4));

        verify(postService).getPost(1L);
    }

    @Test
    void getPost_whenNotFound_returns404() throws Exception {
        when(postService.getPost(99L)).thenThrow(new NotFoundException("Post not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/99"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Post not found"));
    }

    @Test
    void createPost_returns201AndJson() throws Exception {
        PostDto dto = new PostDto(5L, "Title", "Some long text", List.of("tag"), 0, 0);
        when(postService.createPost(any(PostCreateDto.class))).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Title","text":"Some long text","tags":["tag"]}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(5))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Title"));

        PostCreateDto expected = new PostCreateDto();
        expected.setTitle("Title");
        expected.setText("Some long text");
        expected.setTags(List.of("tag"));
        verify(postService).createPost(expected);
    }

    @Test
    void createPost_whenBodyInvalid_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","text":"short","tags":[]}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @Test
    void updatePost_returns200AndJson() throws Exception {
        PostDto dto = new PostDto(1L, "New title", "New long text", List.of("tag"), 2, 3);
        when(postService.updatePost(any(PostUpdateDto.class), eq(1L))).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"title":"New title","text":"New long text","tags":["tag"]}
                                """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("New title"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.commentsCount").value(3));

        verify(postService).updatePost(any(PostUpdateDto.class), eq(1L));
    }

    @Test
    void updatePost_whenBodyInvalid_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","text":"New long text","tags":[]}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @Test
    void updatePost_whenNotFound_returns404() throws Exception {
        when(postService.updatePost(any(PostUpdateDto.class), eq(99L)))
                .thenThrow(new NotFoundException("Post not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":99,"title":"New title","text":"New long text","tags":[]}
                                """))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void updatePostImage_returns200() throws Exception {
        byte[] pngStub = new byte[]{(byte) 137, 80, 78, 71};
        MockMultipartFile file = new MockMultipartFile("image", "avatar.png", "image/png", pngStub);

        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/api/posts/{id}/image", 1L).file(file))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(postService).updatePostImage(any(), eq(1L));
    }

    @Test
    void updatePostImage_whenPostNotFound_returns404() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "avatar.png", "image/png", new byte[]{1, 2, 3});
        doThrow(new NotFoundException("Post not found")).when(postService).updatePostImage(any(), eq(99L));

        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/api/posts/{id}/image", 99L).file(file))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void getImage_returnsBytes() throws Exception {
        byte[] bytes = new byte[]{1, 2, 3};
        when(postService.getImage(1L)).thenReturn(bytes);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/1/image"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().bytes(bytes));
    }

    @Test
    void getImage_whenPostNotFound_returns404() throws Exception {
        when(postService.getImage(99L)).thenThrow(new NotFoundException("Post not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/99/image"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void deletePost_returns204() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        verify(postService).deletePost(1L);
    }

    @Test
    void deletePost_whenNotFound_returns404() throws Exception {
        doThrow(new NotFoundException("Post not found")).when(postService).deletePost(99L);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/99"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void addLikes_returnsNewCount() throws Exception {
        when(postService.addLikes(1L)).thenReturn(6);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts/1/likes"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("6"));

        verify(postService).addLikes(1L);
    }

    @Test
    void addLikes_whenPostNotFound_returns404() throws Exception {
        when(postService.addLikes(99L)).thenThrow(new NotFoundException("Post not found"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts/99/likes"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}
