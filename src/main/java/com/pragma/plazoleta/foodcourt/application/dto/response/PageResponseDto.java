package com.pragma.plazoleta.foodcourt.application.dto.response;

import java.util.List;

public record PageResponseDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
