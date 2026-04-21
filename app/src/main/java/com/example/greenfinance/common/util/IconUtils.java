package com.example.greenfinance.common.util;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.example.greenfinance.R;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 图标工具类
 * 用于加载和管理分类图标等资源
 */
public class IconUtils {
    
    // 内存缓存，避免频繁调用 getIdentifier (反射)
    private static final ConcurrentHashMap<String, Integer> resourceIdCache = new ConcurrentHashMap<>();
    
    /**
     * 加载分类图标到 ImageView
     * 
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param iconIdentifier 图标标识符（drawable 资源名称，支持 res: 前缀）
     */
    public static void loadIcon(@NonNull Context context, @NonNull ImageView imageView, @Nullable String iconIdentifier) {
        loadIcon(context, imageView, iconIdentifier, R.drawable.ic_category_other);
    }

    /**
     * 加载分类图标到 ImageView，支持指定默认图标
     *
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param iconIdentifier 图标标识符
     * @param defaultResId 默认资源 ID
     */
    public static void loadIcon(@NonNull Context context, @NonNull ImageView imageView, @Nullable String iconIdentifier, @DrawableRes int defaultResId) {
        loadIconWithTint(context, imageView, iconIdentifier, defaultResId, 0);
    }

    /**
     * 加载分类图标到 ImageView，支持着色
     *
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param iconIdentifier 图标标识符
     * @param defaultResId 默认资源 ID
     * @param tintColor 着色颜色（如果为 0 则不着色）
     */
    public static void loadIconWithTint(@NonNull Context context, @NonNull ImageView imageView, @Nullable String iconIdentifier, @DrawableRes int defaultResId, @ColorInt int tintColor) {
        int resId = 0;
        if (iconIdentifier != null && !iconIdentifier.trim().isEmpty()) {
            resId = getDrawableResourceId(context, iconIdentifier);
        }

        if (resId == 0) {
            resId = defaultResId;
        }

        // 检查当前显示的图片和颜色是否已经是这个，避免重复设置触发 layout
        Object currentResId = imageView.getTag(R.id.iv_category_icon);
        Object currentTint = imageView.getTag(R.id.iv_sub_indicator); // 借用这个 ID 存颜色，或自定义一个
        if (currentResId instanceof Integer && (int) currentResId == resId &&
            currentTint instanceof Integer && (int) currentTint == tintColor) {
            return;
        }

        if (tintColor != 0) {
            Drawable drawable = ContextCompat.getDrawable(context, resId);
            if (drawable != null) {
                drawable = DrawableCompat.wrap(drawable.mutate());
                DrawableCompat.setTint(drawable, tintColor);
                imageView.setImageDrawable(drawable);
            }
        } else {
            imageView.setImageResource(resId);
        }

        imageView.setTag(R.id.iv_category_icon, resId);
        imageView.setTag(R.id.iv_sub_indicator, tintColor);
    }
    
    /**
     * 批量预加载图标资源 ID 到缓存中
     * 建议在应用启动或进入分类管理界面前调用
     *
     * @param context 上下文
     * @param iconIdentifiers 图标标识符集合
     */
    public static void preloadResources(@NonNull Context context, @Nullable Collection<String> iconIdentifiers) {
        if (iconIdentifiers == null || iconIdentifiers.isEmpty()) return;
        for (String id : iconIdentifiers) {
            getDrawableResourceId(context, id);
        }
    }

    /**
     * 获取带颜色的 Drawable
     *
     * @param context 上下文
     * @param iconIdentifier 图标标识符
     * @param tintColor 颜色（为 0 则不着色）
     * @return Drawable 对象
     */
    @Nullable
    public static Drawable getDrawable(@NonNull Context context, @Nullable String iconIdentifier, @ColorInt int tintColor) {
        int resId = getDrawableResourceId(context, iconIdentifier);
        if (resId == 0) resId = R.drawable.ic_category_other;
        
        Drawable drawable = ContextCompat.getDrawable(context, resId);
        if (drawable != null && tintColor != 0) {
            drawable = DrawableCompat.wrap(drawable.mutate());
            DrawableCompat.setTint(drawable, tintColor);
        }
        return drawable;
    }
    
    /**
     * 根据图标标识符获取 drawable 资源 ID
     * 
     * @param context 上下文
     * @param iconIdentifier 图标标识符（资源名称）
     * @return 资源 ID，如果找不到返回 0
     */
    public static int getDrawableResourceId(Context context, String iconIdentifier) {
        if (iconIdentifier == null || iconIdentifier.trim().isEmpty()) {
            return 0;
        }
        
        String name = iconIdentifier;
        if (name.startsWith("res:")) {
            name = name.substring(4);
        }
        
        // 优先从缓存读取
        Integer cachedId = resourceIdCache.get(name);
        if (cachedId != null) {
            return cachedId;
        }
        
        int resId = context.getResources().getIdentifier(
            name,
            "drawable",
            context.getPackageName()
        );
        
        // 存入缓存
        if (resId != 0) {
            resourceIdCache.put(name, resId);
        }
        
        return resId;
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
