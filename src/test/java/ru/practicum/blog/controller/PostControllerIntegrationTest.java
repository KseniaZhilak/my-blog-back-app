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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.practicum.blog.config.DataSourceConfiguration;
import ru.practicum.blog.config.IntegrationTestConfig;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.service.PostService;

import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitConfig(classes = {IntegrationTestConfig.class, DataSourceConfiguration.class})
@WebAppConfiguration
@TestPropertySource(value = "classpath:test-application.properties")
public class PostControllerIntegrationTest {

    @Autowired
    private WebApplicationContext wac;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private PostService postService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();

        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("""
                    INSERT INTO posts (title, text, likes_count)
                    VALUES ('Главный','Описание',30)
                """);
        jdbcTemplate.execute("""
                    INSERT INTO posts (title, text, likes_count)
                    VALUES ('Тестовый','Длинный текст описания',0)
                """);
    }

    @Test
    void createPost_acceptsJson_andPersists() throws Exception {
        String json = """
                  {"title": "Название поста 3","text": "Текст поста в формате Markdown...","tags": ["tag_1", "tag_2"]}
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("Название поста 3"));

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(3)));
    }

    @Test
    void deletePost_returns204_andRemovesPost() throws Exception {
        mockMvc.perform(delete("/api/posts/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].id").value(2));
    }

    @Test
    void deletePost_removesCommentsAndTags() throws Exception {
        jdbcTemplate.execute("INSERT INTO comments (post_id, text) VALUES (1, 'Комментарий к посту')");
        jdbcTemplate.execute("INSERT INTO post_tags (post_id, tag) VALUES (1, 'java')");

        mockMvc.perform(delete("/api/posts/1"))
                .andExpect(status().isNoContent());

        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comments WHERE post_id = 1", Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post_tags WHERE post_id = 1", Integer.class));
    }

    @Test
    void deletePost_whenNotFound_returns404_andKeepsOtherPosts() throws Exception {
        mockMvc.perform(delete("/api/posts/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Post not found"));

        mockMvc.perform(get("/api/posts"))
                .andExpect(jsonPath("$.posts", hasSize(2)));
    }

    @Test
    void getPosts_withoutSearch_returnsAllNewestFirst() throws Exception {
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(2)))
                .andExpect(jsonPath("$.posts[0].id").value(2))
                .andExpect(jsonPath("$.posts[1].id").value(1))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(1));
    }

    @Test
    void getPosts_filtersByTitle() throws Exception {
        mockMvc.perform(get("/api/posts").param("search", "Глав"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].title").value("Главный"));
    }

    @Test
    void getPosts_filtersByTitle_ignoringCase() throws Exception {
        mockMvc.perform(get("/api/posts").param("search", "тестов"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].title").value("Тестовый"));
    }

    @Test
    void getPosts_filtersByTag() throws Exception {
        insertTags();

        mockMvc.perform(get("/api/posts").param("search", "#spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].id").value(1))
                .andExpect(jsonPath("$.posts[0].tags", hasSize(2)));
    }

    @Test
    void getPosts_withSeveralTags_returnsPostsHavingAllOfThem() throws Exception {
        insertTags();

        mockMvc.perform(get("/api/posts").param("search", "#java"))
                .andExpect(jsonPath("$.posts", hasSize(2)));

        mockMvc.perform(get("/api/posts").param("search", "#java #spring"))
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].id").value(1));
    }

    @Test
    void getPosts_filtersByTitleAndTag() throws Exception {
        insertTags();

        mockMvc.perform(get("/api/posts").param("search", "Тест #java"))
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].id").value(2));

        mockMvc.perform(get("/api/posts").param("search", "Тест #spring"))
                .andExpect(jsonPath("$.posts", hasSize(0)));
    }

    @Test
    void getPosts_whenNothingMatches_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/posts").param("search", "несуществующий"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(0)))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void getPosts_paginates() throws Exception {
        mockMvc.perform(get("/api/posts").param("pageNumber", "1").param("pageSize", "1"))
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].id").value(2))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.lastPage").value(2));

        mockMvc.perform(get("/api/posts").param("pageNumber", "2").param("pageSize", "1"))
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].id").value(1))
                .andExpect(jsonPath("$.hasPrev").value(true))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void getPosts_withBigPageNumber() throws Exception {
        mockMvc.perform(get("/api/posts").param("pageNumber", "500").param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(0)));
    }

    @Test
    void getPosts_whenPageNumberInvalid_returns400() throws Exception {
        mockMvc.perform(get("/api/posts").param("pageNumber", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldKeepLikeWhenUpdatingPostConcurrently() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicReference<Throwable> error = new AtomicReference<>();

        PostUpdateDto updateDto = new PostUpdateDto(2L, "Новый заголовок", "Новый текст", Collections.emptyList());

        executor.submit(() -> {
            try {
                startLatch.await();
                postService.updatePost(updateDto, 2L);
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                doneLatch.countDown();
            }
        });

        executor.submit(() -> {
            try {
                startLatch.await();
                postService.addLikes(2L);
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                doneLatch.countDown();
            }
        });

        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        assertNull(error.get());

        mockMvc.perform(get("/api/posts/2"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.likesCount").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Новый заголовок"));

    }

    private void insertTags() {
        jdbcTemplate.execute("INSERT INTO post_tags (post_id, tag) VALUES (1, 'java')");
        jdbcTemplate.execute("INSERT INTO post_tags (post_id, tag) VALUES (1, 'spring')");
        jdbcTemplate.execute("INSERT INTO post_tags (post_id, tag) VALUES (2, 'java')");
    }
}
