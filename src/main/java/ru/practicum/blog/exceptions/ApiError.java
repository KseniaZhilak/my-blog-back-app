package ru.practicum.blog.exceptions;

public record ApiError(
        String status, String reason, String message, String timestamp
) {
}
