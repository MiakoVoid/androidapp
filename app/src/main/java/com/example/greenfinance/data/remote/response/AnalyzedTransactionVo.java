package com.example.greenfinance.data.remote.response;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 文本智能记账解析结果
 */
@Data
public class AnalyzedTransactionVo {
    /**
     * 最终金额（自动识别并四舍五入）
     */
    private BigDecimal amount;
    
    /**
     * 自动识别商户
     */
    private String merchant;
    
    /**
     * 自动识别备注
     */
    private String remark;
    
    /**
     * 自动分类名称
     */
    private String categoryName;

    /**
     * 自动分类ID
     */
    private Long categoryId;

    /**
     * 自动子分类ID
     */
    private Long subCategoryId;
    
    /**
     * 账单类型 (1-支出，2-收入)
     */
    private Integer type;
    
    /**
     * 自动识别是否为计划/预计支出
     */
    private Boolean isExpected;
}
