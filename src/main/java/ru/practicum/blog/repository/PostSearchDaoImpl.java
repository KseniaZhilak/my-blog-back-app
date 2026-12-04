package ru.practicum.blog.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.stereotype.Repository;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.model.Tag;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class PostSearchDaoImpl implements PostSearchDao {

    private final NamedParameterJdbcOperations jdbc;

    @Override
    public List<Post> search(String search, List<String> tags, Integer pageNumber, Integer pageSize) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("pageSize", pageSize)
                .addValue("offset", (pageNumber - 1) * pageSize)
                .addValue("search", "%" + search + "%")
                .addValue("tags", tags)
                .addValue("tagsCount", tags.size());

        String sql = "SELECT id, title, text, likes_count FROM posts WHERE title ILIKE :search";
        if (!tags.isEmpty()) {
            sql += " AND id IN (SELECT post_id FROM post_tags WHERE tag IN (:tags)" +
                    " GROUP BY post_id HAVING COUNT(*) = :tagsCount)";
        }
        sql += " ORDER BY id DESC LIMIT :pageSize OFFSET :offset";

        List<Post> posts = jdbc.query(sql, params, BeanPropertyRowMapper.newInstance(Post.class));
        if (posts.isEmpty()) {
            return posts;
        }

        List<Long> ids = posts.stream()
                .map(Post::getId)
                .toList();

        String tagsSql = "SELECT post_id, tag FROM post_tags WHERE post_id IN (:ids)";
        MapSqlParameterSource tagsParams = new MapSqlParameterSource("ids", ids);

        Map<Long, Set<Tag>> tagsByPostId = new HashMap<>();
        jdbc.query(tagsSql, tagsParams, rs -> {
            tagsByPostId
                    .computeIfAbsent(rs.getLong("post_id"), id -> new HashSet<>())
                    .add(new Tag(rs.getString("tag")));
        });

        for (Post post : posts) {
            post.setTags(tagsByPostId.getOrDefault(post.getId(), new HashSet<>()));
        }
        return posts;
    }

    @Override
    public Integer count(String search, List<String> tags) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("search", "%" + search + "%")
                .addValue("tags", tags)
                .addValue("tagsCount", tags.size());
        String sql = "SELECT COUNT(*) FROM posts WHERE title ILIKE :search";
        if (!tags.isEmpty()) {
            sql += " AND id IN (SELECT post_id FROM post_tags WHERE tag IN (:tags)" +
                    " GROUP BY post_id HAVING COUNT(*) = :tagsCount)";
        }
        return jdbc.queryForObject(sql, params, Integer.class);
    }

    @Override
    public Map<Long, Integer> countComments(List<Long> postIds) {
        if (postIds.isEmpty()) {
            return Collections.emptyMap();
        }
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("postIds", postIds);
        String sqlComments = "SELECT post_id, COUNT(*) AS cnt FROM comments WHERE post_id IN (:postIds) GROUP BY post_id";

        Map<Long, Integer> commentsByPostId = new HashMap<>();
        jdbc.query(sqlComments, params, rs -> {
            commentsByPostId.put(rs.getLong("post_id"), rs.getInt("cnt"));
        });

        return commentsByPostId;
    }

    @Override
    public int updateImage(Long id, byte[] imageBytes) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("imageBytes", imageBytes);
        params.addValue("id", id);

        String sqlImage = "UPDATE posts SET image = :imageBytes WHERE id = :id";
        return jdbc.update(sqlImage, params);
    }

    @Override
    public byte[] getImage(Long id) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("id", id);
        String sqlImage = "SELECT image FROM posts WHERE id = :id";
        return jdbc.queryForObject(sqlImage, params, byte[].class);
    }

    @Override
    public Integer updateLikes(Long id) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("id", id);
        String sql = "UPDATE posts SET likes_count = likes_count + 1 WHERE id = :id RETURNING likes_count";

        try {
            return jdbc.queryForObject(sql, params, Integer.class);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

}
