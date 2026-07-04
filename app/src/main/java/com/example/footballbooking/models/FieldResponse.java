package com.example.footballbooking.models;

import java.util.List;
public class FieldResponse {
    private List<Field> fields;
    private Pagination pagination;

    public List<Field> getFields() {
        return fields;
    }

    public Pagination getPagination() {
        return pagination;
    }
}

