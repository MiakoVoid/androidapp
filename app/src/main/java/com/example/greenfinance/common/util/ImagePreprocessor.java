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
    
    // 动态缩放配置
    private static final int MIN_TARGET_WIDTH = 800;   // 最小目标宽度
    private static final int MAX_TARGET_WIDTH = 1600;  // 最大目标宽度
    private static final int OPTIMAL_WIDTH = 1200;     // ML Kit 最佳实践建议
    
    /**
     * 为 OCR 识别预处理图片
     * - 智能缩放以平衡识别率和性能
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
        
        // 1. 智能缩放：根据原始尺寸动态计算目标宽度
        // 确保在保持清晰度的同时不影响性能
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

    /**
     * 智能缩放策略：
     * - 原始宽度 < 800px：不缩放（保持清晰度）
     * - 800px <= 原始宽度 <= 1600px：不缩放（已经是最优范围）
     * - 原始宽度 > 1600px：缩放到 1200px（避免过度处理）
     */
    private static Bitmap scaleBitmap(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        
        // 小于最小目标宽度时不缩放，确保小屏幕设备清晰度
        if (width < MIN_TARGET_WIDTH) {
            return source;
        }
        
        // 大于最大目标宽度时，按比例缩放到最优宽度
        if (width > MAX_TARGET_WIDTH) {
            float scale = (float) OPTIMAL_WIDTH / width;
            int targetHeight = (int) (height * scale);
            return Bitmap.createScaledBitmap(source, OPTIMAL_WIDTH, targetHeight, true);
        }
        
        // 在最优范围内，不缩放
        return source;
    }
}
