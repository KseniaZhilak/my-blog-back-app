package ru.practicum.blog.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.practicum.blog.model.Comment;
import ru.practicum.blog.repository.CommentRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
public class CommentRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE comments ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("""
                    INSERT INTO posts (title, text, likes_count)
                    VALUES ('Первый','Текст',0), ('Второй','Текст',0)
                """);
        jdbcTemplate.execute("""
                    INSERT INTO comments (post_id, text)
                    VALUES (1, 'Комментарий 1'), (1, 'Комментарий 2'), (2, 'Чужой')
                """);
    }

    @Test
    void save_persistsComment() {
        Comment saved = commentRepository.save(new Comment(null, 2L, "Новый"));

        assertNotNull(saved.getId());
        assertEquals("Новый", commentRepository.findById(saved.getId()).orElseThrow().getText());
    }

    @Test
    void findByPostId_returnsOnlyCommentsOfPost() {
        List<Comment> comments = commentRepository.findByPostId(1L);

        assertEquals(2, comments.size());
        assertTrue(comments.stream().allMatch(c -> c.getPostId().equals(1L)));
    }

    @Test
    void findByPostIdAndId_whenCommentBelongsToAnotherPost_returnsEmpty() {
        assertTrue(commentRepository.findByPostIdAndId(1L, 3L).isEmpty());
    }

    @Test
    void countByPostId_returnsNumberOfComments() {
        assertEquals(2, commentRepository.countByPostId(1L));
    }
}
