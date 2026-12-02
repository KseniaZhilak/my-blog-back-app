package ru.practicum.blog.repository;

import org.springframework.data.repository.CrudRepository;
import ru.practicum.blog.model.Comment;

import java.util.Optional;

public interface CommentRepository extends CrudRepository<Comment, Long> {

    long countByPostId(Long postId);

    Optional<Comment> findByPostIdAndId(Long postId, Long id);
}
