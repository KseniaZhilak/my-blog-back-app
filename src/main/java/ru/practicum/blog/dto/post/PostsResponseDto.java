package ru.practicum.blog.dto.post;

import lombok.Data;

import java.util.List;

@Data
public class PostsResponseDto {

    private List<PostDto> posts;
    private Boolean hasPrev;
    private Boolean hasNext;
    private Integer lastPage;

}
