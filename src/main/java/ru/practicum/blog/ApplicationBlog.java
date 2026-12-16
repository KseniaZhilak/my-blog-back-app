package ru.practicum.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class ApplicationBlog {

    public static void main(String[] args) {
        SpringApplication.run(ApplicationBlog.class);
    }
}
