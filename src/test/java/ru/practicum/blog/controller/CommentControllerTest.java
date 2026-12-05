package ru.practicum.blog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.practicum.blog.config.WebTestConfig;
import ru.practicum.blog.dto.post.CommentCreateDto;
import ru.practicum.blog.dto.post.CommentDto;
import ru.practicum.blog.dto.post.CommentUpdateDto;
import ru.practicum.blog.exceptions.NotFoundException;
import ru.practicum.blog.service.CommentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = WebTestConfig.class)
@WebAppConfiguration
class CommentControllerTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private CommentService commentService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        reset(commentService);
    }

    @Test
    void getComments_returns200AndList() throws Exception {
        when(commentService.getComments(10L)).thenReturn(List.of(
                commentDto(1L, 10L, "First comment"),
                commentDto(2L, 10L, "Second comment")
        ));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/10/comments"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].text").value("First comment"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[1].id").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("$[1].postId").value(10));

        verify(commentService).getComments(10L);
    }

    @Test
    void getComments_whenNoComments_returnsEmptyList() throws Exception {
        when(commentService.getComments(10L)).thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/10/comments"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(0));
    }

    @Test
    void getComments_whenPostNotFound_returns404() throws Exception {
        when(commentService.getComments(99L)).thenThrow(new NotFoundException("Post not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/99/comments"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Post not found"));
    }

    @Test
    void getComment_returns200AndJson() throws Exception {
        when(commentService.getComment(10L, 1L)).thenReturn(commentDto(1L, 10L, "Comment text"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/10/comments/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.postId").value(10))
                .andExpect(MockMvcResultMatchers.jsonPath("$.text").value("Comment text"));

        verify(commentService).getComment(10L, 1L);
    }

    @Test
    void getComment_whenNotFound_returns404() throws Exception {
        when(commentService.getComment(10L, 99L)).thenThrow(new NotFoundException("Comment not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/10/comments/99"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Comment not found"));
    }

    @Test
    void createComment_returns200AndJson() throws Exception {
        when(commentService.createComment(eq(10L), any(CommentCreateDto.class)))
                .thenReturn(commentDto(1L, 10L, "New comment text"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts/10/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"New comment text"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.text").value("New comment text"));

        CommentCreateDto expected = new CommentCreateDto();
        expected.setText("New comment text");
        verify(commentService).createComment(10L, expected);
    }

    @Test
    void createComment_whenPostNotFound_returns404() throws Exception {
        when(commentService.createComment(eq(99L), any(CommentCreateDto.class)))
                .thenThrow(new NotFoundException("Post not found"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts/99/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"New comment text"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void createComment_whenTextBlank_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts/10/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":""}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(commentService);
    }

    @Test
    void createComment_whenTextTooShort_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts/10/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"short"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(commentService);
    }

    @Test
    void updateComment_returns200AndJson() throws Exception {
        when(commentService.updateComment(eq(10L), eq(1L), any(CommentUpdateDto.class)))
                .thenReturn(commentDto(1L, 10L, "Updated comment text"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/10/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Updated comment text"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.text").value("Updated comment text"));

        CommentUpdateDto expected = new CommentUpdateDto();
        expected.setText("Updated comment text");
        verify(commentService).updateComment(10L, 1L, expected);
    }

    @Test
    void updateComment_whenNotFound_returns404() throws Exception {
        when(commentService.updateComment(eq(10L), eq(99L), any(CommentUpdateDto.class)))
                .thenThrow(new NotFoundException("Comment not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/10/comments/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Updated comment text"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void updateComment_whenTextBlank_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/10/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":""}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(commentService);
    }

    @Test
    void updateComment_whenTextTooShort_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/api/posts/10/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"short"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(commentService);
    }

    @Test
    void deleteComment_returns204() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/10/comments/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        verify(commentService).deleteComment(10L, 1L);
    }

    @Test
    void deleteComment_whenNotFound_returns404() throws Exception {
        doThrow(new NotFoundException("Comment not found")).when(commentService).deleteComment(10L, 99L);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/10/comments/99"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    private CommentDto commentDto(Long id, Long postId, String text) {
        CommentDto dto = new CommentDto();
        dto.setId(id);
        dto.setPostId(postId);
        dto.setText(text);
        return dto;
    }
}
