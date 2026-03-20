package com.example.greenfinance.data.remote.response;

import com.example.greenfinance.data.model.CategoryKeyword;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * 关键词列表响应类
 */
public class KeywordListResponse {
    private int total;
    private int pages;
    @SerializedName(value = "current", alternate = {"pageNum"})
    private int current;
    @SerializedName(value = "size", alternate = {"pageSize"})
    private int size;
    @SerializedName(value = "records", alternate = {"list"})
    private List<CategoryKeyword> records;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<CategoryKeyword> getRecords() {
        return records;
    }

    public void setRecords(List<CategoryKeyword> records) {
        this.records = records;
    }
}
