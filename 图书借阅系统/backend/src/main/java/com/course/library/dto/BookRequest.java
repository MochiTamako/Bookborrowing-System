package com.course.library.dto;

import java.math.BigDecimal;

public record BookRequest(
        String bookNo,
        String title,
        String author,
        String publisher,
        Long categoryId,
        BigDecimal price,
        Integer totalCount,
        Integer availableCount,
        Integer status
) {
}
