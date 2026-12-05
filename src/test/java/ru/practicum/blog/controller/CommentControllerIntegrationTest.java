package ru.practicum.blog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.practicum.blog.config.DataSourceConfiguration;
import ru.practicum.blog.config.IntegrationTestConfig;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitConfig(classes = {IntegrationTestConfig.class, DataSourceConfiguration.class})
@WebAppConfiguration
@TestPropertySource(value = "classpath:test-application.properties")
public class CommentControllerIntegrationTest {

    @Autowired
    private WebApplicationContext wac;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE comments ALTER COLUMN id RESTART WITH 1");

        jdbcTemplate.execute("INSERT INTO posts (title, text, likes_count) VALUES ('Главный', 'Описание', 30)");
        jdbcTemplate.execute("INSERT INTO posts (title, text, likes_count) VALUES ('Тестовый', 'Длинный текст описания', 25)");

        jdbcTemplate.execute("INSERT INTO comments (post_id, text) VALUES (1, 'Первый комментарий')");
        jdbcTemplate.execute("INSERT INTO comments (post_id, text) VALUES (1, 'Второй комментарий')");
        jdbcTemplate.execute("INSERT INTO comments (post_id, text) VALUES (2, 'Комментарий ко второму посту')");
    }

    @Test
    void getComments_returnsOnlyCommentsOfPost() throws Exception {
        mockMvc.perform(get("/api/posts/1/comments"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].postId").value(1))
                .andExpect(jsonPath("$[1].postId").value(1));
    }

    @Test
    void getComment_returnsComment() throws Exception {
        mockMvc.perform(get("/api/posts/1/comments/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.postId").value(1))
                .andExpect(jsonPath("$.text").value("Второй комментарий"));
    }

    @Test
    void getComment_whenNotFound_returns404() throws Exception {
        mockMvc.perform(get("/api/posts/1/comments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Comment not found"));
    }

    @Test
    void getComment_whenCommentBelongsToAnotherPost_returns404() throws Exception {
        mockMvc.perform(get("/api/posts/1/comments/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createComment_persistsComment() throws Exception {
        mockMvc.perform(post("/api/posts/2/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Новый комментарий к посту"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.postId").value(2))
                .andExpect(jsonPath("$.text").value("Новый комментарий к посту"));

        mockMvc.perform(get("/api/posts/2/comments"))
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/posts/2"))
                .andExpect(jsonPath("$.commentsCount").value(2));
    }

    @Test
    void createComment_whenTextTooShort_returns400() throws Exception {
        mockMvc.perform(post("/api/posts/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"short"}
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(3, countComments());
    }

    @Test
    void updateComment_changesText() throws Exception {
        mockMvc.perform(put("/api/posts/1/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"Обновлённый комментарий"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.postId").value(1))
                .andExpect(jsonPath("$.text").value("Обновлённый комментарий"));

        mockMvc.perform(get("/api/posts/1/comments/1"))
                .andExpect(jsonPath("$.text").value("Обновлённый комментарий"));
    }

    @Test
    void updateComment_whenTextBlank_returns400_andKeepsOldText() throws Exception {
        mockMvc.perform(put("/api/posts/1/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":""}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/posts/1/comments/1"))
                .andExpect(jsonPath("$.text").value("Первый комментарий"));
    }

    @Test
    void deleteComment_returns204_andRemovesComment() throws Exception {
        mockMvc.perform(delete("/api/posts/1/comments/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/posts/1/comments/1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/posts/1/comments"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    private int countComments() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comments", Integer.class);
    }
}
