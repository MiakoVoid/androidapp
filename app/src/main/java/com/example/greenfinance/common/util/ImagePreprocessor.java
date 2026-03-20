package com.example.greenfinance.common.util;

import android.graphics.Bitmap;
import android.graphics.Color;

/**
 * 图片预处理工具类
 * 用于 OCR 识别前的图片优化
 */
public class ImagePreprocessor {
    
    /**
     * 为 OCR 识别预处理图片
     * - 转换为灰度图
     * - 增强对比度
     * - 适度缩放以平衡识别率和性能
     * 
     * @param source 原始图片
     * @return 处理后的图片
     */
    public static Bitmap preprocessForOcr(Bitmap source) {
        if (source == null) {
            return null;
        }
        
        // 1. 适度缩放：如果图片太大，OCR 可能会变慢；如果太小，识别率下降
        // 建议宽度在 1000-1500px 左右
        Bitmap scaledBitmap = scaleBitmap(source);
        
        int width = scaledBitmap.getWidth();
        int height = scaledBitmap.getHeight();
        
        // 2. 灰度化和对比度增强
        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = scaledBitmap.getPixel(x, y);
                
                // 转换为灰度
                int gray = convertToGray(pixel);
                
                // 线性对比度拉伸 (简单增强)
                // 假设输入范围 0-255，我们希望拉伸中间部分
                int enhanced = (int) (1.2 * (gray - 128) + 128);
                enhanced = Math.max(0, Math.min(255, enhanced));
                
                result.setPixel(x, y, Color.rgb(enhanced, enhanced, enhanced));
            }
        }
        
        if (scaledBitmap != source) {
            scaledBitmap.recycle();
        }
        
        return result;
    }

    private static Bitmap scaleBitmap(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int targetWidth = 1200;
        
        if (width <= targetWidth) {
            return source;
        }
        
        float scale = (float) targetWidth / width;
        int targetHeight = (int) (height * scale);
        
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true);
    }
    
    /**
     * 将 RGB 颜色转换为灰度值
     * 使用加权平均法：0.299R + 0.587G + 0.114B
     * 
     * @param color ARGB 格式的颜色值
     * @return 灰度值 (0-255)
     */
    private static int convertToGray(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        
        // 使用加权平均，更符合人眼感知
        return (int) (0.299 * r + 0.587 * g + 0.114 * b);
    }
}
