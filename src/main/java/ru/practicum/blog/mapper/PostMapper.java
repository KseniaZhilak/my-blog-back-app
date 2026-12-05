package ru.practicum.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import ru.practicum.blog.dto.post.PostCreateDto;
import ru.practicum.blog.dto.post.PostDto;
import ru.practicum.blog.dto.post.PostUpdateDto;
import ru.practicum.blog.dto.post.PostsResponseDto;
import ru.practicum.blog.model.Post;
import ru.practicum.blog.model.Tag;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface PostMapper {

    PostDto toDto(Post post, Integer commentsCount);

    @Mapping(target = "text", source = "post.text", qualifiedByName = "shortText")
    PostDto toShortDto(Post post, Integer commentsCount);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "likesCount", constant = "0")
    Post toEntity(PostCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "likesCount", ignore = true)
    void updatePost(PostUpdateDto dto, @MappingTarget Post post);

    PostsResponseDto toPostsResponseDto(List<PostDto> posts, Boolean hasPrev, Boolean hasNext, Integer lastPage);

    default List<String> tagsToStrings(Set<Tag> tags) {
        return tags == null ? new ArrayList<>() : tags.stream().map(Tag::tag).sorted().toList();
    }

    default Set<Tag> stringsToTags(List<String> tags) {
        return tags == null ? new HashSet<>() : tags.stream().map(Tag::new).collect(Collectors.toSet());
    }

    @Named("shortText")
    default String shortText(String text) {
        return text.length() > 128 ? text.substring(0, 128) + "..." : text;
    }

}