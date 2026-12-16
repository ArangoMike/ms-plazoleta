package com.pragma.plazoleta.foodcourt.domain.model;

import com.pragma.plazoleta.foodcourt.domain.exception.InvalidPaginationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaginationTest {

    @ParameterizedTest
    @CsvSource({"0, 1", "0, 10", "3, 50"})
    void constructor_withValidValues_createsPagination(int page, int size) {
        assertDoesNotThrow(() -> new Pagination(page, size));
    }

    @ParameterizedTest
    @CsvSource({"-1, 10", "0, 0", "0, -5", "0, 51"})
    void constructor_withInvalidValues_throwsInvalidPagination(int page, int size) {
        assertThrows(InvalidPaginationException.class, () -> new Pagination(page, size));
    }

    @Test
    void constructor_withMaxSize_isAllowed() {
        assertDoesNotThrow(() -> new Pagination(0, Pagination.MAX_SIZE));
    }
}
