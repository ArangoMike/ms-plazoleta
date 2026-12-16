package com.pragma.plazoleta.foodcourt.domain.model;

import com.pragma.plazoleta.foodcourt.domain.exception.InvalidPaginationException;

public record Pagination(int page, int size) {

    public static final int MAX_SIZE = 50;

    public Pagination {
        if (page < 0 || size < 1 || size > MAX_SIZE) {
            throw new InvalidPaginationException(MAX_SIZE);
        }
    }
}
