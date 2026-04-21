package com.example.greenfinance.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;
import lombok.Getter;

@Getter
@Entity(tableName = "expected_expenses")
@Data
public class ExpectedExpense {
    @PrimaryKey
    private long id;
    private long userId;
    private BigDecimal amount;
    private long categoryId;
    private Long subCategoryId;
    private String merchant;
    private String remark;
    private Date dueDate;
    private int status; // 1-待支付，2-已支付，3-已取消
    private int type; // 1-支出，2-收入
    private Date createTime;
    private Date updateTime;

    @Getter
    public enum PaymentStatus {
        PAID("paid"),
        UNPAID("unpaid");

        private final String value;

        PaymentStatus(String value) {
            this.value = value;
        }

    }

    private String paymentStatus = PaymentStatus.UNPAID.getValue();
    // Getter 和 Setter 方法
    private String categoryName;
    private String categoryIcon;

    // 构造函数
    public ExpectedExpense() {
    }

    @Ignore
    public ExpectedExpense(long id, BigDecimal amount, String merchant, String remark) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.remark = remark;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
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

    public void setSubCategoryId(Long subCategoryId) {
        this.subCategoryId = subCategoryId;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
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

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
