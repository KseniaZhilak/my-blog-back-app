package ru.practicum.blog.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.model.Tag;
import ru.practicum.blog.repository.PostRepository;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
public class PostRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void setup() {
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
        jdbcTemplate.execute("INSERT INTO post_tags (post_id, tag) VALUES (1, 'java')");
    }

    @Test
    void save_PostToDatabase() {
        Post post = new Post(null, "test_title", "text", 0, Set.of());

        postRepository.save(post);
        List<Post> all = postRepository.findAll();

        Post saved = all.stream().filter(u -> u.getId().equals(3L)).findFirst().orElse(null);
        assertNotNull(saved);

        assertEquals("test_title", saved.getTitle());
        assertEquals("text", saved.getText());
        assertEquals(0, saved.getLikesCount());
        assertEquals(Set.of(), saved.getTags());

    }

    @Test
    void search_byTitle_returnsMatchingPostsOnly() {
        List<Post> found = postRepository.search("глав", List.of(), 1, 10);

        assertEquals(1, found.size());
        assertEquals("Главный", found.getFirst().getTitle());
        assertEquals(1, postRepository.count("глав", List.of()));
    }

    @Test
    void search_byTag_returnsPostsWithTag() {
        List<Post> found = postRepository.search("", List.of("java"), 1, 10);

        assertEquals(1, found.size());
        assertEquals(1L, found.getFirst().getId());
        assertEquals(Set.of(new Tag("java")), found.getFirst().getTags());
    }

    @Test
    void updateLikes_incrementsAndReturnsNewValue() {
        assertEquals(31, postRepository.updateLikes(1L));
    }

    @Test
    void updateLikes_whenPostNotFound_returnsNull() {
        assertNull(postRepository.updateLikes(999L));
    }
}
