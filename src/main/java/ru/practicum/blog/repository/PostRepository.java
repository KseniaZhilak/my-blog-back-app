package ru.practicum.blog.repository;

import org.springframework.data.repository.ListCrudRepository;
import ru.practicum.blog.model.Post;

public interface PostRepository extends ListCrudRepository<Post, Long>, PostSearchDao {

}
