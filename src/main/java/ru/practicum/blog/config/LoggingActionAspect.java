package ru.practicum.blog.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class LoggingActionAspect {

    @Pointcut("within(ru.practicum.blog.service..*)")
    public void serviceMethods() {
    }

    @Around("serviceMethods()")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        log.debug("Вызов {} с аргументами {}", method, descArgs(joinPoint.getArgs()));

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.debug("{} завершён за {} мс, результат: {}", method, System.currentTimeMillis() - start, descValue(result));
            return result;
        } catch (Throwable e) {
            log.warn("{} завершился с ошибкой за {} мс: {}", method, System.currentTimeMillis() - start, e.getMessage());
            throw e;
        }
    }

    private String descArgs(Object[] args) {
        return Arrays.stream(args)
                .map(this::descValue)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    private String descValue(Object obj) {
        if (obj instanceof MultipartFile file) {
            return "file " + file.getOriginalFilename() + ", " + file.getSize() + " bytes)";
        }
        if (obj instanceof byte[] bytes) {
            return "<" + bytes.length + " bytes>";
        }
        return String.valueOf(obj);
    }
}
