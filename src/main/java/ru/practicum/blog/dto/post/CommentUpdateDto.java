package ru.practicum.blog.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentUpdateDto {

    @NotBlank
    @Size(min = 10, max = 2000)
    private String text;

}
