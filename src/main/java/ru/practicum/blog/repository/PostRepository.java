package ru.practicum.blog.repository;

import org.springframework.data.repository.CrudRepository;
import ru.practicum.blog.model.Post;

public interface PostRepository extends CrudRepository<Post, Long> {
}
