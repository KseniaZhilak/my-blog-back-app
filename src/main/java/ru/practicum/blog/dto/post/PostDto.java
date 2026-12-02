package ru.practicum.blog.dto.post;

import lombok.Data;

import java.util.List;

@Data
public class PostDto {

    private Long id;
    private String title;
    private String text;
    private List<String> tags;
    private Integer likesCount;
    private Integer commentsCount;

}
