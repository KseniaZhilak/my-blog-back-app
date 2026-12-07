package ru.practicum.blog.repository;

import org.springframework.data.repository.CrudRepository;
import ru.practicum.blog.model.PostUpdate;

public interface PostUpdateRepository extends CrudRepository<PostUpdate, Long> {
}
