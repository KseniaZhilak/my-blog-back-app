package ru.practicum.blog.dto.post;

import lombok.Data;

@Data
public class CommentDto {

    private Long id;
    private String text;
    private Long postId;

}
