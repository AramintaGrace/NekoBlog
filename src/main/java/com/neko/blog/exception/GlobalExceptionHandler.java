package com.neko.blog.exception;

import com.neko.blog.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 统一处理异常，避免泄露敏感信息
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return Result.error("参数验证失败", errors);
    }
    
    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleRuntimeException(RuntimeException ex) {
        logger.error("运行时异常: ", ex);
        // 生产环境返回通用错误信息，不泄露详细错误
        String message = "操作失败，请稍后重试";
        // 开发环境可以返回详细错误（通过配置控制）
        if (isDevelopment()) {
            message = ex.getMessage();
        }
        return Result.error(message);
    }
    
    /**
     * 处理所有其他异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception ex) {
        logger.error("系统异常: ", ex);
        String message = "系统错误，请稍后重试";
        if (isDevelopment()) {
            message = ex.getMessage();
        }
        return Result.error(message);
    }
    
    /**
     * 处理消息队列异常
     */
    @ExceptionHandler(AmqpException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleAmqpException(AmqpException ex) {
        logger.error("消息队列异常: ", ex);
        return Result.error("消息处理失败，请稍后重试");
    }

    /**
     * 判断是否为开发环境
     */
    private boolean isDevelopment() {
        String profile = System.getProperty("spring.profiles.active");
        return profile != null && profile.contains("dev");
    }
}

