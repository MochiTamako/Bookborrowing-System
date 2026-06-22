package com.course.library.controller;

import com.course.library.common.ApiResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务参数异常。
     *
     * @param exception 异常对象
     * @return 失败响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<String> handleIllegalArgument(IllegalArgumentException exception) {
        return ApiResponse.fail(exception.getMessage());
    }

    /**
     * 处理数据库访问异常。
     *
     * @param exception 异常对象
     * @return 失败响应
     */
    @ExceptionHandler(DataAccessException.class)
    public ApiResponse<String> handleDataAccess(DataAccessException exception) {
        return ApiResponse.fail("数据库操作失败：" + exception.getMostSpecificCause().getMessage());
    }

    /**
     * 处理系统未知异常。
     *
     * @param exception 异常对象
     * @return 失败响应
     */
    @ExceptionHandler(Exception.class)
    public ApiResponse<String> handleException(Exception exception) {
        return ApiResponse.fail("系统异常：" + exception.getMessage());
    }
}
