package com.example.greenfinance.data.model;

import lombok.Data;

@Data
public class CategoryKeyword {
    private Long id;
    private Long userId;
    private Long categoryId;
    private Long subCategoryId;
    private String keyword;
    private String matchValue;
    private Integer type;
    private Integer weight;
    private Integer status;
    private String createTime;
    private String updateTime;
    private transient String categoryDisplay;
    private transient String typeDisplay;


}
