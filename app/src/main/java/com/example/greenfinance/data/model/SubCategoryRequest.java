package com.example.greenfinance.data.model;

import lombok.Data;

@Data
public class SubCategoryRequest {
    private Long id;
    private Long categoryId;
    private String name;
    private String iconIdentifier;
    private Integer sortOrder;

}
