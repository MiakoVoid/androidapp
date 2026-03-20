package com.example.greenfinance.data.model;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

public class Bill {
    @SerializedName(value = "id", alternate = {"billId"})
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private BigDecimal originalAmount;
    private BigDecimal refundAmount;
    private int type; // 1-支出，2-收入
    private long categoryId;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getSubCategoryId() {
        return subCategoryId;
    }

    public void setSubCategoryId(Long subCategoryId) {
        this.subCategoryId = subCategoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSubCategoryName() {
        return subCategoryName;
    }

    public void setSubCategoryName(String subCategoryName) {
        this.subCategoryName = subCategoryName;
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getCategoryIcon() {
        return categoryIcon;
    }

    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon;
    }

    public Date getBillTime() {
        return billTime;
    }

    public void setBillTime(Date billTime) {
        this.billTime = billTime;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    // 构造函数
    public Bill() {
    }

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
