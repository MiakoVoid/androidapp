package com.example.greenfinance.common.avatar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.greenfinance.common.util.SecurePreferences;

import java.io.File;

/**
 * 头像加载工具类
 * 用于从本地或网络加载头像图片到 ImageView
 */
public class AvatarLoader {
    
    /**
     * 加载当前用户的头像到 ImageView
     * 优先使用本地缓存，如果没有则使用远程 URL
     * 
     * @param context 上下文
     * @param imageView 目标 ImageView
     */
    public static void loadAvatar(@NonNull Context context, @NonNull ImageView imageView) {
        String localPath = SecurePreferences.getAvatarLocalPath();
        String avatarUri = SecurePreferences.getAvatarUri();
        
        if (localPath != null && !localPath.isEmpty()) {
            File avatarFile = new File(localPath);
            if (avatarFile.exists() && avatarFile.isFile()) {
                // 从本地文件加载
                Bitmap bitmap = BitmapFactory.decodeFile(localPath);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
        }
        
        if (avatarUri != null && !avatarUri.isEmpty()) {
            // 使用 Glide 加载远程头像
            com.bumptech.glide.Glide.with(context)
                    .load(avatarUri)
                    .placeholder(com.example.greenfinance.R.drawable.default_avatar)
                    .error(com.example.greenfinance.R.drawable.default_avatar)
                    .circleCrop()
                    .into(imageView);
        } else {
            // 没有头像，使用默认头像
            imageView.setImageResource(com.example.greenfinance.R.drawable.default_avatar);
        }
    }
    
    /**
     * 根据用户 ID 加载头像
     * 尝试从本地缓存加载指定用户的头像
     * 
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param userId 用户 ID
     */
    public static void loadAvatarByUserId(@NonNull Context context, @NonNull ImageView imageView, long userId) {
        AvatarManager avatarManager = new AvatarManager();
        String cachedPath = avatarManager.getCachedAvatarPath(context, userId);
        
        if (cachedPath != null && !cachedPath.isEmpty()) {
            File avatarFile = new File(cachedPath);
            if (avatarFile.exists() && avatarFile.isFile()) {
                Bitmap bitmap = BitmapFactory.decodeFile(cachedPath);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
        }
        
        // 如果找不到缓存，使用默认头像
        imageView.setImageResource(com.example.greenfinance.R.drawable.default_avatar);
    }
    
    /**
     * 从 Uri 加载头像
     * 
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param uri 图片 Uri
     */
    public static void loadAvatarFromUri(@NonNull Context context, @NonNull ImageView imageView, @Nullable Uri uri) {
        if (uri == null) {
            imageView.setImageResource(com.example.greenfinance.R.drawable.default_avatar);
            return;
        }
        
        try {
            Bitmap bitmap = BitmapFactory.decodeStream(context.getContentResolver().openInputStream(uri));
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            } else {
                imageView.setImageResource(com.example.greenfinance.R.drawable.default_avatar);
            }
        } catch (Exception e) {
            imageView.setImageResource(com.example.greenfinance.R.drawable.default_avatar);
        }
    }
    
    /**
     * 清除头像缓存
     * 
     * @param context 上下文
     * @param userId 用户 ID，如果为 0 或负数则清除所有缓存
     */
    public static void clearAvatarCache(@NonNull Context context, long userId) {
        AvatarManager avatarManager = new AvatarManager();
        
        if (userId > 0) {
            avatarManager.clearAvatarCache(context, userId);
        } else {
            avatarManager.clearAllAvatarCache(context);
        }
    }
}
