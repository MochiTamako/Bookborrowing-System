package com.course.library.common;

public record ApiResponse<T>(boolean success, String message, T data) {

    /**
     * 构造成功响应。
     *
     * @param data 返回数据
     * @return 成功响应对象
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "操作成功", data);
    }

    /**
     * 构造失败响应。
     *
     * @param message 错误信息
     * @return 失败响应对象
     */
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
