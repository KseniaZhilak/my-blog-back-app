package ru.practicum.blog.repository;

import org.springframework.data.repository.ListCrudRepository;
import ru.practicum.blog.model.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends ListCrudRepository<Comment, Long> {

    long countByPostId(Long postId);

    Optional<Comment> findByPostIdAndId(Long postId, Long id);

    List<Comment> findByPostId(Long postId);
}
