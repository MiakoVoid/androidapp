package com.example.greenfinance.data.model;

import java.math.BigDecimal;
import java.util.Date;

public class ExpectedExpense {
    private long id;
    private long userId;
    private BigDecimal amount;
    private long categoryId;
    private Long subCategoryId;
    private String merchant;
    private String remark;
    private Date dueDate;
    private int status; // 1-待支付，2-已支付，3-已取消
    private Date createTime;
    private Date updateTime;

    public enum PaymentStatus {
        PAID("paid"),
        UNPAID("unpaid");

        private final String value;

        PaymentStatus(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static PaymentStatus fromValue(String value) {
            for (PaymentStatus status : PaymentStatus.values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            return UNPAID;
        }
    }

    private String paymentStatus = PaymentStatus.UNPAID.getValue();
    private String categoryName;
    private String categoryIcon;

    // 构造函数
    public ExpectedExpense() {
    }

    public ExpectedExpense(long id, BigDecimal amount, String merchant, String remark) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.remark = remark;
    }

    // Getter 和 Setter 方法
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryIcon() {
        return categoryIcon;
    }

    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon;
    }
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public long getCategoryId() {
        return categoryId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExpectedExpense that = (ExpectedExpense) o;
        return id == that.id &&
                status == that.status &&
                java.util.Objects.equals(paymentStatus, that.paymentStatus) &&
                (amount != null ? amount.compareTo(that.amount) == 0 : that.amount == null) &&
                java.util.Objects.equals(remark, that.remark) &&
                java.util.Objects.equals(dueDate, that.dueDate);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, amount, remark, dueDate, status, paymentStatus);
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

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
        if (status == 2) {
            this.paymentStatus = PaymentStatus.PAID.getValue();
        } else if (status == 1) {
            this.paymentStatus = PaymentStatus.UNPAID.getValue();
        } else if (paymentStatus == null || paymentStatus.trim().isEmpty()) {
            this.paymentStatus = PaymentStatus.UNPAID.getValue();
        }
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
        if (PaymentStatus.PAID.getValue().equals(paymentStatus)) {
            this.status = 2;
        } else if (PaymentStatus.UNPAID.getValue().equals(paymentStatus) && this.status == 0) {
            this.status = 1;
        }
    }

    public boolean isPaid() {
        return status == 2 || PaymentStatus.PAID.getValue().equals(paymentStatus);
    }

    public boolean isCanceled() {
        return status == 3;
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
}
