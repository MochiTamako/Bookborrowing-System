package com.course.library.dto;

public record BorrowRequest(Long bookId, Long readerId, Integer days) {
}
