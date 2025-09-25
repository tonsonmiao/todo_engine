package com.sleekflow.todoengine.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PageUtil unit tests
 */
class PageUtilTest {

    @Test
    void createPageParams_ShouldCreateCorrectParams_WhenValidInput() {
        // Given
        int page = 2;
        int size = 10;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(20, params.getOffset()); // page * size = 2 * 10
        assertEquals(10, params.getLimit());
        assertNull(params.getSortBy());
        assertNull(params.getSortDirection());
    }

    @Test
    void createPageParams_ShouldCreateCorrectParams_WhenValidInputWithSorting() {
        // Given
        int page = 1;
        int size = 5;
        String sortBy = "createdAt";
        String sortDirection = "DESC";

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size, sortBy, sortDirection);

        // Then
        assertNotNull(params);
        assertEquals(5, params.getOffset()); // page * size = 1 * 5
        assertEquals(5, params.getLimit());
        assertEquals("createdAt", params.getSortBy());
        assertEquals("DESC", params.getSortDirection());
    }

    @Test
    void createPageParams_ShouldHandleNegativePage_WhenPageIsNegative() {
        // Given
        int page = -1;
        int size = 10;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(0, params.getOffset()); // 0 * 10 = 0
        assertEquals(10, params.getLimit());
    }

    @Test
    void createPageParams_ShouldHandleZeroOrNegativeSize_WhenSizeIsInvalid() {
        // Given
        int page = 2;
        int size = 0;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(40, params.getOffset()); // 2 * 20 (default size)
        assertEquals(20, params.getLimit()); // default size
    }

    @Test
    void createPageParams_ShouldHandleNegativeSize_WhenSizeIsNegative() {
        // Given
        int page = 1;
        int size = -5;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(20, params.getOffset()); // 1 * 20 (default size)
        assertEquals(20, params.getLimit()); // default size
    }

    @Test
    void createPageParams_ShouldLimitMaxSize_WhenSizeExceedsMaximum() {
        // Given
        int page = 1;
        int size = 150; // exceeds max size of 100

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(100, params.getOffset()); // 1 * 100 (limited size)
        assertEquals(100, params.getLimit()); // limited to max size
    }

    @Test
    void createPageParams_ShouldHandleZeroPage_WhenPageIsZero() {
        // Given
        int page = 0;
        int size = 10;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(0, params.getOffset()); // 0 * 10 = 0
        assertEquals(10, params.getLimit());
    }

    @Test
    void createPageParams_ShouldHandleNullSortBy_WhenSortByIsNull() {
        // Given
        int page = 1;
        int size = 10;
        String sortBy = null;
        String sortDirection = "ASC";

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size, sortBy, sortDirection);

        // Then
        assertNotNull(params);
        assertEquals(10, params.getOffset());
        assertEquals(10, params.getLimit());
        assertNull(params.getSortBy());
        assertEquals("ASC", params.getSortDirection());
    }

    @Test
    void createPageParams_ShouldHandleNullSortDirection_WhenSortDirectionIsNull() {
        // Given
        int page = 1;
        int size = 10;
        String sortBy = "name";
        String sortDirection = null;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size, sortBy, sortDirection);

        // Then
        assertNotNull(params);
        assertEquals(10, params.getOffset());
        assertEquals(10, params.getLimit());
        assertEquals("name", params.getSortBy());
        assertNull(params.getSortDirection());
    }

    @Test
    void createPageParams_ShouldHandleBothNullSorting_WhenBothSortingParamsAreNull() {
        // Given
        int page = 1;
        int size = 10;
        String sortBy = null;
        String sortDirection = null;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size, sortBy, sortDirection);

        // Then
        assertNotNull(params);
        assertEquals(10, params.getOffset());
        assertEquals(10, params.getLimit());
        assertNull(params.getSortBy());
        assertNull(params.getSortDirection());
    }

    @Test
    void createPageParams_ShouldHandleLargePageNumbers_WhenPageIsLarge() {
        // Given
        int page = 100;
        int size = 5;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(500, params.getOffset()); // 100 * 5 = 500
        assertEquals(5, params.getLimit());
    }

    @Test
    void createPageParams_ShouldHandleEdgeCaseSize_WhenSizeIsExactlyMax() {
        // Given
        int page = 2;
        int size = 100; // exactly max size

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(200, params.getOffset()); // 2 * 100 = 200
        assertEquals(100, params.getLimit());
    }

    @Test
    void createPageParams_ShouldHandleEdgeCaseSize_WhenSizeIsOne() {
        // Given
        int page = 5;
        int size = 1;

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size);

        // Then
        assertNotNull(params);
        assertEquals(5, params.getOffset()); // 5 * 1 = 5
        assertEquals(1, params.getLimit());
    }

    @Test
    void createPageParams_ShouldHandleEmptyStringSortBy_WhenSortByIsEmpty() {
        // Given
        int page = 1;
        int size = 10;
        String sortBy = "";
        String sortDirection = "DESC";

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size, sortBy, sortDirection);

        // Then
        assertNotNull(params);
        assertEquals(10, params.getOffset());
        assertEquals(10, params.getLimit());
        assertEquals("", params.getSortBy());
        assertEquals("DESC", params.getSortDirection());
    }

    @Test
    void createPageParams_ShouldHandleEmptyStringSortDirection_WhenSortDirectionIsEmpty() {
        // Given
        int page = 1;
        int size = 10;
        String sortBy = "name";
        String sortDirection = "";

        // When
        PageUtil.PageParams params = PageUtil.createPageParams(page, size, sortBy, sortDirection);

        // Then
        assertNotNull(params);
        assertEquals(10, params.getOffset());
        assertEquals(10, params.getLimit());
        assertEquals("name", params.getSortBy());
        assertEquals("", params.getSortDirection());
    }
}
