package com.example.greenfinance.common.util;

import android.content.Context;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.greenfinance.R;

/**
 * 图标工具类
 * 用于加载和管理分类图标等资源
 */
public class IconUtils {
    
    /**
     * 加载分类图标到 ImageView
     * 
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param iconIdentifier 图标标识符（drawable 资源名称，支持 res: 前缀）
     */
    public static void loadIcon(@NonNull Context context, @NonNull ImageView imageView, @Nullable String iconIdentifier) {
        if (iconIdentifier == null || iconIdentifier.trim().isEmpty()) {
            // 使用默认图标
            imageView.setImageResource(R.drawable.ic_category_other);
            return;
        }

        // 处理前缀
        String cleanIdentifier = iconIdentifier.trim();
        if (cleanIdentifier.startsWith("res:")) {
            cleanIdentifier = cleanIdentifier.substring(4);
        } else if (cleanIdentifier.startsWith("file:")) {
            // 目前暂不支持本地文件加载，如果需要支持可在这里扩展
            // cleanIdentifier = cleanIdentifier.substring(5);
            imageView.setImageResource(R.drawable.ic_category_other);
            return;
        }
        
        int resId = getDrawableResourceId(context, cleanIdentifier);
        if (resId != 0) {
            imageView.setImageResource(resId);
        } else {
            // 如果找不到对应的资源，使用默认图标
            imageView.setImageResource(R.drawable.ic_category_other);
        }
    }
    
    /**
     * 根据图标标识符获取 drawable 资源 ID
     * 
     * @param context 上下文
     * @param iconIdentifier 图标标识符（资源名称）
     * @return 资源 ID，如果找不到返回 0
     */
    public static int getDrawableResourceId(@NonNull Context context, @NonNull String iconIdentifier) {
        if (iconIdentifier == null || iconIdentifier.trim().isEmpty()) {
            return 0;
        }

        String name = iconIdentifier.trim();
        // 兼容带前缀的情况
        if (name.startsWith("res:")) {
            name = name.substring(4);
        }
        
        return context.getResources().getIdentifier(
            name,
            "drawable",
            context.getPackageName()
        );
    }
    
    /**
     * 获取默认的支出分类图标
     * 
     * @return 默认图标资源 ID
     */
    @DrawableRes
    public static int getDefaultExpenseIcon() {
        return R.drawable.ic_category_other;
    }
    
    /**
     * 获取默认的收入分类图标
     * 
     * @return 默认图标资源 ID
     */
    @DrawableRes
    public static int getDefaultIncomeIcon() {
        return R.drawable.ic_category_salary;
    }
}
