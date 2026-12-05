package ru.practicum.blog.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {
        "ru.practicum.blog.controller",
        "ru.practicum.blog.service",
        "ru.practicum.blog.repository",
        "ru.practicum.blog.mapper",
        "ru.practicum.blog.exceptions"
})
public class IntegrationTestConfig {
}
