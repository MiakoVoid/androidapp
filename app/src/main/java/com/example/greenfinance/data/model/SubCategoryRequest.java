package com.example.greenfinance.data.model;

public class SubCategoryRequest {
    private Long id;
    private Long categoryId;
    private String name;
    private String iconIdentifier;
    private Integer sortOrder;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIconIdentifier() {
        return iconIdentifier;
    }

    public void setIconIdentifier(String iconIdentifier) {
        this.iconIdentifier = iconIdentifier;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
