package ru.practicum.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.practicum.blog.dto.comment.CommentCreateDto;
import ru.practicum.blog.dto.comment.CommentDto;
import ru.practicum.blog.dto.comment.CommentUpdateDto;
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
