package ru.practicum.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @Id
    private Long id;

    private Long postId;

    private String text;
}
