package com.pragma.plazoleta.foodcourt.domain.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PageResultTest {

    @Test
    void map_transformsContentAndKeepsMetadata() {
        PageResult<String> page = new PageResult<>(List.of("a", "bb"), 1, 2, 5, 3);

        PageResult<Integer> mapped = page.map(String::length);

        assertEquals(List.of(1, 2), mapped.content());
        assertEquals(1, mapped.page());
        assertEquals(2, mapped.size());
        assertEquals(5, mapped.totalElements());
        assertEquals(3, mapped.totalPages());
    }

    @Test
    void content_isImmutableCopy() {
        List<String> source = new ArrayList<>(List.of("a"));
        PageResult<String> page = new PageResult<>(source, 0, 10, 1, 1);

        source.add("b");

        assertEquals(List.of("a"), page.content());
        assertThrows(UnsupportedOperationException.class, () -> page.content().add("c"));
    }
}
