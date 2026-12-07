package ru.practicum.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.practicum.blog.dto.post.CommentCreateDto;
import ru.practicum.blog.dto.post.CommentDto;
import ru.practicum.blog.dto.post.CommentUpdateDto;
import ru.practicum.blog.model.Comment;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface CommentMapper {

    CommentDto toDto(Comment comment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "postId", ignore = true)
    Comment toEntity(CommentCreateDto commentDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "postId", ignore = true)
    void updateComment(CommentUpdateDto commentDto, @MappingTarget Comment comment);

}
