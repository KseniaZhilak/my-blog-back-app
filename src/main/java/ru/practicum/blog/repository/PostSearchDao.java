package ru.practicum.blog.repository;

import ru.practicum.blog.model.Post;

import java.util.List;
import java.util.Map;

public interface PostSearchDao {

    List<Post> search(String search, List<String> tags, Integer pageNumber, Integer pageSize);

    Integer count(String search, List<String> tags);

    Map<Long, Integer> countComments(List<Long> postIds);

    int updateImage(Long id, byte[] imageBytes);

    byte[] getImage(Long id);

    Integer updateLikes(Long id);
}
