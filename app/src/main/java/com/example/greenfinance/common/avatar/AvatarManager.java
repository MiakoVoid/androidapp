package com.example.greenfinance.common.avatar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * 头像管理器
 * 负责处理头像图片的压缩、裁剪和本地存储
 */
public class AvatarManager {
    
    /**
     * 头像文件目录名称
     */
    private static final String AVATAR_DIR_NAME = "avatars";
    
    /**
     * 压缩后的头像质量（0-100）
     */
    private static final int COMPRESS_QUALITY = 85;
    
    /**
     * 头像目标宽度（像素）
     */
    private static final int TARGET_WIDTH = 400;
    
    /**
     * 头像目标高度（像素）
     */
    private static final int TARGET_HEIGHT = 400;
    
    /**
     * 将 Uri 指向的图片压缩并保存为头像文件
     *
     * @param context 上下文
     * @param sourceUri 原始图片 Uri
     * @param userId 用户 ID，用于生成文件名
     * @return 压缩后的头像文件
     * @throws IOException 处理失败时抛出异常
     */
    public File compressToAvatarFile(Context context, Uri sourceUri, long userId) throws IOException {
        // 创建头像目录
        File avatarDir = getAvatarDirectory(context);
        if (!avatarDir.exists()) {
            avatarDir.mkdirs();
        }
        
        // 生成文件名：avatar_{userId}.jpg
        String fileName = "avatar_" + userId + ".jpg";
        File outputFile = new File(avatarDir, fileName);
        
        // 解码并压缩图片
        Bitmap bitmap = decodeSampledBitmapFromUri(context, sourceUri, TARGET_WIDTH, TARGET_HEIGHT);
        if (bitmap == null) {
            throw new IOException("无法解码图片");
        }
        
        // 压缩并保存
        FileOutputStream fos = new FileOutputStream(outputFile);
        try {
            bitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESS_QUALITY, fos);
            fos.flush();
        } finally {
            fos.close();
            if (!bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
        
        return outputFile;
    }
    
    /**
     * 从 Uri 解码并缩放图片，减少内存占用
     *
     * @param context 上下文
     * @param uri 图片 Uri
     * @param reqWidth 目标宽度
     * @param reqHeight 目标高度
     * @return 缩放后的 Bitmap
     */
    private Bitmap decodeSampledBitmapFromUri(Context context, Uri uri, int reqWidth, int reqHeight) {
        // 首先获取图片尺寸
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(is, null, options);
        } catch (IOException e) {
            return null;
        }
        
        // 计算缩放比例
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        
        // 解码图片
        options.inJustDecodeBounds = false;
        
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(is, null, options);
            // 如果需要，进行精确缩放
            if (bitmap != null) {
                return resizeBitmap(bitmap, reqWidth, reqHeight);
            }
            return null;
        } catch (IOException e) {
            return null;
        }
    }
    
    /**
     * 计算合适的 inSampleSize 值
     *
     * @param options 图片选项
     * @param reqWidth 目标宽度
     * @param reqHeight 目标高度
     * @return 缩放比例
     */
    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;
        
        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        
        return inSampleSize;
    }
    
    /**
     * 等比缩放 Bitmap
     *
     * @param bitmap 原始 Bitmap
     * @param reqWidth 目标宽度
     * @param reqHeight 目标高度
     * @return 缩放后的 Bitmap
     */
    private Bitmap resizeBitmap(Bitmap bitmap, int reqWidth, int reqHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // 计算缩放比例，保持宽高比
        float scaleWidth = (float) reqWidth / width;
        float scaleHeight = (float) reqHeight / height;
        float scale = Math.min(scaleWidth, scaleHeight);
        
        // 如果不需要放大，则返回原图
        if (scale >= 1.0f) {
            return bitmap;
        }
        
        // 创建缩放后的 Bitmap
        int newWidth = Math.round(width * scale);
        int newHeight = Math.round(height * scale);
        
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
        
        // 回收原图（如果不是原图）
        if (scaledBitmap != bitmap && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
        
        return scaledBitmap;
    }
    
    /**
     * 获取头像存储目录
     *
     * @param context 上下文
     * @return 头像目录的 File 对象
     */
    private File getAvatarDirectory(Context context) {
        File dir = new File(context.getFilesDir(), AVATAR_DIR_NAME);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }
    
    /**
     * 获取本地缓存的头像文件路径
     *
     * @param context 上下文
     * @param userId 用户 ID
     * @return 头像文件路径，如果不存在则返回 null
     */
    public String getCachedAvatarPath(Context context, long userId) {
        File avatarDir = getAvatarDirectory(context);
        String fileName = "avatar_" + userId + ".jpg";
        File avatarFile = new File(avatarDir, fileName);
        
        if (avatarFile.exists() && avatarFile.isFile()) {
            return avatarFile.getAbsolutePath();
        }
        
        return null;
    }
    
    /**
     * 清除指定用户的本地头像缓存
     *
     * @param context 上下文
     * @param userId 用户 ID
     */
    public void clearAvatarCache(Context context, long userId) {
        File avatarDir = getAvatarDirectory(context);
        String fileName = "avatar_" + userId + ".jpg";
        File avatarFile = new File(avatarDir, fileName);
        
        if (avatarFile.exists() && avatarFile.isFile()) {
            avatarFile.delete();
        }
    }
    
    /**
     * 清除所有本地头像缓存
     *
     * @param context 上下文
     */
    public void clearAllAvatarCache(Context context) {
        File avatarDir = getAvatarDirectory(context);
        if (avatarDir.exists() && avatarDir.isDirectory()) {
            File[] files = avatarDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.getName().startsWith("avatar_")) {
                        file.delete();
                    }
                }
            }
        }
    }
}
