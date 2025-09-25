package com.sleekflow.todoengine.common.util;

/**
 * Pagination utility class for MyBatis
 * Provides pagination parameters and sorting support
 */
public class PageUtil {
    
    /**
     * Pagination parameters for MyBatis queries
     */
    public static class PageParams {
        /** SQL OFFSET value */
        private final int offset;
        
        /** SQL LIMIT value */
        private final int limit;
        
        /** Sort field name */
        private final String sortBy;
        
        /** Sort direction (ASC/DESC) */
        private final String sortDirection;
        
        /**
         * Create pagination parameters
         * @param offset SQL OFFSET value
         * @param limit SQL LIMIT value
         * @param sortBy Sort field name
         * @param sortDirection Sort direction
         */
        public PageParams(int offset, int limit, String sortBy, String sortDirection) {
            this.offset = offset;
            this.limit = limit;
            this.sortBy = sortBy;
            this.sortDirection = sortDirection;
        }
        
        public int getOffset() { return offset; }
        public int getLimit() { return limit; }
        public String getSortBy() { return sortBy; }
        public String getSortDirection() { return sortDirection; }
    }
    
    /**
     * Create pagination parameters without sorting
     * @param page Page number (0-based)
     * @param size Page size
     * @return PageParams object
     */
    public static PageParams createPageParams(int page, int size) {
        return createPageParams(page, size, null, null);
    }
    
    /**
     * Create pagination parameters with sorting
     * @param page Page number (0-based)
     * @param size Page size (max 100, default 20)
     * @param sortBy Sort field name
     * @param sortDirection Sort direction (ASC/DESC)
     * @return PageParams object
     */
    public static PageParams createPageParams(int page, int size, String sortBy, String sortDirection) {
        if (page < 0) page = 0;
        if (size <= 0) size = 20;
        if (size > 100) size = 100;
        
        int offset = page * size;
        return new PageParams(offset, size, sortBy, sortDirection);
    }
}
