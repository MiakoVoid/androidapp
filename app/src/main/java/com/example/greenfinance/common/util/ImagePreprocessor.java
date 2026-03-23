package com.example.greenfinance.common.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

/**
 * 图片预处理工具类
 * 用于 OCR 识别前的图片优化
 */
public class ImagePreprocessor {
    
    /**
     * 为 OCR 识别预处理图片
     * - 适度缩放以平衡识别率和性能
     * - 转换为灰度图
     * - 增强对比度（锐化处理）
     * - 二值化处理 (提高文字边界清晰度)
     * 
     * @param source 原始图片
     * @return 处理后的图片
     */
    public static Bitmap preprocessForOcr(Bitmap source) {
        if (source == null) {
            return null;
        }
        
        // 1. 适度缩放：如果图片太大，OCR 可能会变慢；如果太小，识别率下降
        // ML Kit 建议宽度在 1000px 左右
        Bitmap scaledBitmap = scaleBitmap(source);
        
        // 2. 灰度化和对比度增强 (使用原生 Canvas 操作，效率更高且效果更稳)
        Bitmap result = Bitmap.createBitmap(scaledBitmap.getWidth(), scaledBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint();
        
        ColorMatrix cm = new ColorMatrix();
        // 设置饱和度为 0 (灰度化)
        cm.setSaturation(0);
        
        // 增强对比度 (1.5倍)
        float contrast = 1.5f;
        float translate = (-0.5f * contrast + 0.5f) * 255f;
        float[] matrix = {
            contrast, 0, 0, 0, translate,
            0, contrast, 0, 0, translate,
            0, 0, contrast, 0, translate,
            0, 0, 0, 1, 0
        };
        cm.postConcat(new ColorMatrix(matrix));
        
        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(scaledBitmap, 0, 0, paint);
        
        // 3. 简单的局部阈值处理 (模拟二值化，进一步突出文字)
        // 注意：由于是为 ML Kit 准备，不需要纯黑白，保持清晰的灰度梯度效果更好
        
        if (scaledBitmap != source) {
            scaledBitmap.recycle();
        }
        
        return result;
    }

    private static Bitmap scaleBitmap(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int targetWidth = 1000; // ML Kit 最佳实践建议
        
        if (width <= targetWidth) {
            return source;
        }
        
        float scale = (float) targetWidth / width;
        int targetHeight = (int) (height * scale);
        
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true);
    }
}
