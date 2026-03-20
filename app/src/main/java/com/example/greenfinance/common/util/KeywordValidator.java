package com.example.greenfinance.common.util;

/**
 * 关键词验证工具类
 */
public class KeywordValidator {
    
    /**
     * 最大长度限制
     */
    public static final int MAX_LENGTH = 50;
    
    /**
     * 最小长度限制
     */
    public static final int MIN_LENGTH = 1;
    
    /**
     * 清理关键词（去除首尾空格）
     * @param keyword 原始关键词
     * @return 清理后的关键词
     */
    public static String sanitize(String keyword) {
        if (keyword == null) {
            return null;
        }
        return keyword.trim();
    }
    
    /**
     * 验证关键词是否合法
     * @param keyword 关键词
     * @return 如果合法返回 null，否则返回错误信息
     */
    public static String validate(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return "请输入关键词";
        }
        
        if (keyword.length() < MIN_LENGTH) {
            return "关键词长度不能少于" + MIN_LENGTH + "个字符";
        }
        
        if (keyword.length() > MAX_LENGTH) {
            return "关键词长度不能超过" + MAX_LENGTH + "个字符";
        }
        
        return null;
    }
    
    /**
     * 验证 match-value 是否合法
     * @param matchValue match-value
     * @return 如果合法返回 null，否则返回错误信息
     */
    public static String validateMatchValue(String matchValue) {
        if (matchValue == null || matchValue.trim().isEmpty()) {
            return "请输入 match-value";
        }
        
        if (matchValue.length() > MAX_LENGTH) {
            return "match-value 长度不能超过" + MAX_LENGTH + "个字符";
        }
        
        return null;
    }
}
