package com.example.footballbooking.models;

import java.util.List;

public class SearchResponse {

    private List<Field> fields;
    private Pagination pagination;

    public List<Field> getFields() {
        return fields;
    }

    public Pagination getPagination() {
        return pagination;
    }

    // ================= INNER CLASS =================
    public static class Pagination {

        private int page;
        private int limit;
        private int total;
        private int pages;

        public int getPage() {
            return page;
        }

        public int getLimit() {
            return limit;
        }

        public int getTotal() {
            return total;
        }

        public int getPages() {
            return pages;
        }
    }
}
