package com.example.greenfinance.data.model;


import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Entity(tableName = "bills")
@Data
public class Bill {
    @PrimaryKey
    @SerializedName(value = "id", alternate = {"billId", "recordId"})
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private BigDecimal originalAmount;
    private BigDecimal refundAmount;
    @androidx.annotation.NonNull
    private BillType type; // 使用枚举：EXPENSE-支出，INCOME-收入
    private Long categoryId;
    private Long subCategoryId;
    private String categoryName;
    private String subCategoryName;
    @SerializedName(value = "merchant", alternate = {"location"})
    private String merchant;
    private String remark;
    private String orderNumber; // 添加订单编号字段
    private String categoryIcon; // 分类图标字段
    private Date billTime;
    private String paymentMethod;
    private Date createTime;
    private Date updateTime;

    // 构造函数
    public Bill() {
    }

    @Ignore
    public Bill(Long id, BigDecimal amount, String categoryName, String merchant, Date billTime) {
        this.id = id;
        this.amount = amount;
        this.categoryName = categoryName;
        this.merchant = merchant;
        this.billTime = billTime;
    }
    
    /**
     * 获取完整的分类名称（主分类 + 子分类）
     * @return 完整的分类名称
     */
    public String getFullCategoryName() {
        // 只有当子分类ID存在且名称不为空时才显示子分类
        if (subCategoryId != null && subCategoryName != null && !subCategoryName.isEmpty()) {
            return categoryName + " - " + subCategoryName;
        }
        return categoryName;
    }
}
