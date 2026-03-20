package com.example.greenfinance.data.remote.response;

import com.example.greenfinance.data.model.Bill;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import lombok.Data;

/**
 * 账单列表响应类
 */
public class BillListResponse {
    private int total;
    private int pages;
    @SerializedName(value = "current", alternate = {"pageNum"})
    private int current;
    @SerializedName(value = "size", alternate = {"pageSize"})
    private int size;
    @SerializedName(value = "records", alternate = {"list"})
    private List<Bill> records;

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

    public List<Bill> getRecords() {
        return records;
    }

    public void setRecords(List<Bill> records) {
        this.records = records;
    }
}
