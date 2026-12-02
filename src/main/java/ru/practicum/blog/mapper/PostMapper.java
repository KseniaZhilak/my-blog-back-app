package ru.practicum.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.model.Post;

@Mapper
public interface PostMapper {

    PostDto toDto(Post post);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "likesCount", constant = "0")
    @Mapping(target = "commentsCount", constant = "0")
    Post toEntity(PostCreateDto dto);

}