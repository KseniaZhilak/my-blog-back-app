package ru.practicum.blog.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import ru.practicum.blog.mapper.CommentMapper;
import ru.practicum.blog.mapper.PostMapper;
import ru.practicum.blog.repository.CommentRepository;
import ru.practicum.blog.repository.PostRepository;
import ru.practicum.blog.repository.PostUpdateRepository;

@Configuration
@ComponentScan("ru.practicum.blog.service")
public class AppTestConfig {

    @Bean
    @Primary
    public PostRepository postRepository() {
        return Mockito.mock(PostRepository.class);
    }

    @Bean
    @Primary
    public PostUpdateRepository postUpdateRepository() {
        return Mockito.mock(PostUpdateRepository.class);
    }

    @Bean
    @Primary
    public CommentRepository commentRepository() {
        return Mockito.mock(CommentRepository.class);
    }

    @Bean
    @Primary
    public PostMapper postMapper() {
        return Mockito.mock(PostMapper.class);
    }

    @Bean
    @Primary
    public CommentMapper commentMapper() {
        return Mockito.mock(CommentMapper.class);
    }
}
