package ru.practicum.blog.model;

import org.springframework.data.relational.core.mapping.Table;

@Table("post_tags")
public record Tag(String tag) {

}
