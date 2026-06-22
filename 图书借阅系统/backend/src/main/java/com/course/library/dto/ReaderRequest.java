package com.course.library.dto;

public record ReaderRequest(
        String readerNo,
        String name,
        String phone,
        String email,
        Integer status
) {
}
