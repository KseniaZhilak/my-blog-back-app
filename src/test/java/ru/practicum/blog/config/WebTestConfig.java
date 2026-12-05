package ru.practicum.blog.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import ru.practicum.blog.service.CommentService;
import ru.practicum.blog.service.PostService;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {
        "ru.practicum.blog.controller",
        "ru.practicum.blog.exceptions"
})
public class WebTestConfig {

    @Bean
    @Primary
    public PostService postService() {
        return Mockito.mock(PostService.class);
    }

    @Bean
    @Primary
    public CommentService commentService() {
        return Mockito.mock(CommentService.class);
    }
}
