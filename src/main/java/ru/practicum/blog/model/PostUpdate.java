package ru.practicum.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.util.HashSet;
import java.util.Set;

@Table("posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostUpdate {

    @Id
    private Long id;
    private String title;
    private String text;

    @MappedCollection(idColumn = "post_id")
    private Set<Tag> tags = new HashSet<>();

}
