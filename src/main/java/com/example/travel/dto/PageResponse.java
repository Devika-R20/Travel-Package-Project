package com.example.travel.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> data,
        long page,
        long limit,
        long total,
        long totalPages) {
}
