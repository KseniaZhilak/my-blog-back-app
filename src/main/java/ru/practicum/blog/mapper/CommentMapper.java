package ru.practicum.blog.mapper;

import org.mapstruct.Mapper;
import ru.practicum.blog.dto.post.CommentDto;
import ru.practicum.blog.model.Comment;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface CommentMapper {

    CommentDto toDto(Comment comment);

}
