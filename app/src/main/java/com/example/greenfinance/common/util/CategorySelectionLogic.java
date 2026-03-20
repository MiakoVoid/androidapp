package com.example.greenfinance.common.util;

/**
 * 分类选择逻辑辅助类
 * 处理主分类和子分类的选择交互逻辑
 */
public class CategorySelectionLogic {
    
    /**
     * 动作：直接选中主分类（无子分类或第二次点击）
     */
    public static final int ACTION_SELECT_MAIN = 1;
    
    /**
     * 动作：展开/收起子分类列表
     */
    public static final int ACTION_TOGGLE_EXPAND = 2;
    
    /**
     * 当前展开的分类 ID
     */
    private Long expandedCategoryId = null;
    
    /**
     * 上次点击的分类 ID
     */
    private Long lastClickedCategoryId = null;
    
    /**
     * 处理主分类点击事件
     * 
     * @param categoryId 主分类 ID
     * @param hasSub 是否有子分类
     * @return 执行的动作：ACTION_SELECT_MAIN 或 ACTION_TOGGLE_EXPAND
     */
    public int onMainCategoryClicked(long categoryId, boolean hasSub) {
        // 如果没有子分类，直接选中
        if (!hasSub) {
            lastClickedCategoryId = categoryId;
            expandedCategoryId = null;
            return ACTION_SELECT_MAIN;
        }
        
        // 如果有子分类
        if (expandedCategoryId != null && expandedCategoryId == categoryId) {
            // 当前分类已展开，再次点击则选中该分类
            expandedCategoryId = null;
            lastClickedCategoryId = categoryId;
            return ACTION_SELECT_MAIN;
        } else {
            // 展开新的分类
            expandedCategoryId = categoryId;
            lastClickedCategoryId = categoryId;
            return ACTION_TOGGLE_EXPAND;
        }
    }
    
    /**
     * 获取当前展开的分类 ID
     * 
     * @return 展开的分类 ID，如果没有则为 null
     */
    public Long getExpandedCategoryId() {
        return expandedCategoryId;
    }
    
    /**
     * 清除展开状态
     */
    public void clearExpansion() {
        expandedCategoryId = null;
        lastClickedCategoryId = null;
    }
    
    /**
     * 重置选择状态
     */
    public void reset() {
        clearExpansion();
    }
}
