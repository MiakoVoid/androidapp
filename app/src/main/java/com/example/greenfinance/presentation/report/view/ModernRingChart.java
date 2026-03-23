package com.example.greenfinance.presentation.report.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.CategoryExpense;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 现代感环形图组件
 * 采用原生 Canvas 绘制，支持 Material 3 视觉规范、最小扇区可见度保证、引导线、流畅动画与交互反馈
 */
public class ModernRingChart extends View {
    private static final String TAG = "ModernRingChart";

    private List<CategoryExpense> dataList = new ArrayList<>();
    private final List<Paint> segmentPaints = new ArrayList<>();
    private final List<Float> sectorAngles = new ArrayList<>(); // 存储计算后的起始角度和扫过角度
    
    private Paint centerTextPaint;
    private Paint centerValuePaint;
    private Paint labelPaint;
    private Paint leaderLinePaint;

    private float animationProgress = 0f;
    private final RectF chartRect = new RectF();
    private float ringThicknessValue = 0f;
    private float holeRadiusValue = 0f;

    private int selectedIndex = -1;
    private float selectionExpandProgress = 0f; // 选中时的扩充进度
    private ValueAnimator mainAnimator;
    private ValueAnimator selectionAnimator;
    private String centerTitle = "总支出";
    private String centerValue = "¥0.00";
    private String originalTotalValue = "¥0.00";

    // 自定义属性
    private float attrRingThickness = 0;
    private float attrHoleRadius = 0;
    private float attrCenterTextSize = 0;
    private float attrCenterValueSize = 0;
    private float attrLabelSize = 0;
    private int attrAnimationDuration = 800;
    private float attrMinSectorAngle = 4f; // 约 3dp 在常见屏幕上的等效角度

    private int[] colorPalette;

    public ModernRingChart(Context context) {
        this(context, null);
    }

    public ModernRingChart(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ModernRingChart(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private void init(@Nullable AttributeSet attrs) {
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.ModernRingChart);
            attrRingThickness = a.getDimension(R.styleable.ModernRingChart_ringThickness, dp2px(24));
            attrHoleRadius = a.getDimension(R.styleable.ModernRingChart_holeRadius, 0);
            attrCenterTextSize = a.getDimension(R.styleable.ModernRingChart_centerTextSize, sp2px(12));
            attrCenterValueSize = a.getDimension(R.styleable.ModernRingChart_centerValueSize, sp2px(18));
            attrLabelSize = a.getDimension(R.styleable.ModernRingChart_labelSize, sp2px(12));
            attrAnimationDuration = a.getInt(R.styleable.ModernRingChart_animationDuration, 800);
            attrMinSectorAngle = a.getFloat(R.styleable.ModernRingChart_minSectorAngle, 4f);
            a.recycle();
        }

        colorPalette = new int[]{
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary),
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorTertiary),
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorSecondary),
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorError),
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorTertiaryContainer),
                Color.parseColor("#FF8A65"), // 高对比度补充色
                Color.parseColor("#4DB6AC"),
                Color.parseColor("#7986CB"),
                Color.parseColor("#D4E157"),
                Color.parseColor("#F06292")
        };

        centerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerTextPaint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant));
        centerTextPaint.setTextSize(attrCenterTextSize > 0 ? attrCenterTextSize : sp2px(12));
        centerTextPaint.setTextAlign(Paint.Align.CENTER);

        centerValuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerValuePaint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface));
        centerValuePaint.setTextSize(attrCenterValueSize > 0 ? attrCenterValueSize : sp2px(18));
        centerValuePaint.setFakeBoldText(true);
        centerValuePaint.setTextAlign(Paint.Align.CENTER);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant));
        labelPaint.setTextSize(attrLabelSize > 0 ? attrLabelSize : sp2px(12));

        leaderLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        leaderLinePaint.setStyle(Paint.Style.STROKE);
        leaderLinePaint.setStrokeWidth(dp2px(1));
        leaderLinePaint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutline));

        setClickable(true);
    }

    public void setData(List<CategoryExpense> data, String totalValue) {
        long startTime = System.currentTimeMillis();
        this.dataList = data != null ? data : new ArrayList<>();
        this.originalTotalValue = totalValue != null ? totalValue : "¥0.00";
        this.centerValue = originalTotalValue;
        this.selectedIndex = -1;
        this.centerTitle = "总支出";
        calculateSectorAngles();
        updatePaints();
        startAnimation();
        Log.d(TAG, "setData initialization time: " + (System.currentTimeMillis() - startTime) + "ms");
    }

    /**
     * 计算每个扇区的真实绘制角度，确保最小可见度
     */
    private void calculateSectorAngles() {
        sectorAngles.clear();
        if (dataList.isEmpty()) return;

        int n = dataList.size();
        float totalAmount = 0f;
        for (CategoryExpense item : dataList) {
            if (item.getAmount() != null) {
                totalAmount += item.getAmount().floatValue();
            }
        }

        if (totalAmount <= 0) return;

        float remainingAngle = 360f;
        int smallSectorsCount = 0;

        // 第一遍：识别极小扇区并分配最小角度
        float[] angles = new float[n];
        for (int i = 0; i < n; i++) {
            float rawAngle = (dataList.get(i).getAmount().floatValue() / totalAmount) * 360f;
            if (rawAngle < attrMinSectorAngle) {
                angles[i] = attrMinSectorAngle;
                remainingAngle -= attrMinSectorAngle;
                smallSectorsCount++;
            } else {
                angles[i] = -1; // 标记待后续按比例分配
            }
        }

        // 第二遍：分配剩余角度给普通扇区
        float remainingAmount = 0f;
        for (int i = 0; i < n; i++) {
            if (angles[i] == -1) remainingAmount += dataList.get(i).getAmount().floatValue();
        }

        float currentStartAngle = -90f;
        for (int i = 0; i < n; i++) {
            float sweep;
            if (angles[i] == attrMinSectorAngle) {
                sweep = attrMinSectorAngle;
            } else if (remainingAmount > 0) {
                sweep = (dataList.get(i).getAmount().floatValue() / remainingAmount) * remainingAngle;
            } else {
                sweep = 0;
            }
            sectorAngles.add(currentStartAngle);
            sectorAngles.add(sweep);
            currentStartAngle += sweep;
        }
    }

    private void updatePaints() {
        segmentPaints.clear();
        for (int i = 0; i < dataList.size(); i++) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(colorPalette[i % colorPalette.length]);
            p.setStrokeWidth(attrRingThickness > 0 ? attrRingThickness : dp2px(24));
            segmentPaints.add(p);
        }
    }

    private void startAnimation() {
        if (mainAnimator != null) {
            mainAnimator.cancel();
        }
        mainAnimator = ValueAnimator.ofFloat(0f, 1f);
        mainAnimator.setDuration(attrAnimationDuration);
        mainAnimator.setInterpolator(new DecelerateInterpolator());
        mainAnimator.addUpdateListener(animation -> {
            animationProgress = (float) animation.getAnimatedValue();
            postInvalidateOnAnimation(); // 使用更高效的刷新方式
        });
        mainAnimator.start();
    }

    private void startSelectionAnimation() {
        if (selectionAnimator != null) {
            selectionAnimator.cancel();
        }
        selectionAnimator = ValueAnimator.ofFloat(0f, 1f);
        selectionAnimator.setDuration(150); // 弹性交互需快速响应
        selectionAnimator.setInterpolator(new AnticipateOvershootInterpolator(1.2f));
        selectionAnimator.addUpdateListener(animation -> {
            selectionExpandProgress = (float) animation.getAnimatedValue();
            postInvalidateOnAnimation();
        });
        selectionAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (mainAnimator != null) {
            mainAnimator.cancel();
            mainAnimator = null;
        }
        if (selectionAnimator != null) {
            selectionAnimator.cancel();
            selectionAnimator = null;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // 减少内边距，让图表更大
        float padding = dp2px(16); 
        float size = Math.min(w, h) - padding * 2;
        chartRect.set((w - size) / 2f, (h - size) / 2f, (w + size) / 2f, (h + size) / 2f);
        
        // 增加圆环厚度，比例更协调
        ringThicknessValue = attrRingThickness > 0 ? attrRingThickness : size * 0.22f;
        holeRadiusValue = (size - ringThicknessValue) / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (dataList.isEmpty() || sectorAngles.isEmpty()) return;

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;

        // 绘制环形段
        for (int i = 0; i < dataList.size(); i++) {
            float startAngle = sectorAngles.get(i * 2);
            float sweepAngle = sectorAngles.get(i * 2 + 1) * animationProgress;
            
            Paint paint = segmentPaints.get(i);
            RectF drawRect = new RectF(chartRect);

            if (i == selectedIndex) {
                float expand = dp2px(6) * selectionExpandProgress;
                drawRect.inset(-expand, -expand);
                paint.setStrokeWidth(ringThicknessValue + expand * 2);
                paint.setShadowLayer(dp2px(8), 0, dp2px(4), Color.argb(40, 0, 0, 0));
            } else {
                paint.setStrokeWidth(ringThicknessValue);
                paint.clearShadowLayer();
            }

            // 只有当有多个扇区时才绘制间隙
            float gap = (dataList.size() > 1 && sweepAngle > 4f) ? 1.0f : 0f;
            canvas.drawArc(drawRect, startAngle + gap, Math.max(0.1f, sweepAngle - gap * 2), false, paint);
        }

        // 绘制中心文字，调整位置避免重叠
        float textHeight = centerTextPaint.descent() - centerTextPaint.ascent();
        float valueHeight = centerValuePaint.descent() - centerValuePaint.ascent();
        float totalHeight = textHeight + valueHeight + dp2px(4);

        float startY = centerY - totalHeight / 2f - centerTextPaint.ascent();
        canvas.drawText(centerTitle, centerX, startY, centerTextPaint);

        float valueY = startY + valueHeight + dp2px(2);
        canvas.drawText(centerValue, centerX, valueY, centerValuePaint);
    }

    private void drawLeaderLineAndLabel(Canvas canvas, float midAngle, int index) {
        // 逻辑已移除，由外部图例列表替代
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX() - getWidth() / 2f;
            float y = event.getY() - getHeight() / 2f;
            float distance = (float) Math.sqrt(x * x + y * y);

            // 扩展触控热区：不仅在环内，外扩 24dp 也视为点击（适配 48dp 规范）
            float touchSlop = dp2px(24);
            if (distance >= holeRadiusValue - ringThicknessValue - touchSlop && 
                distance <= holeRadiusValue + ringThicknessValue + touchSlop) {
                
                float angle = (float) Math.toDegrees(Math.atan2(y, x));
                if (angle < 0) angle += 360f;
                angle = (angle + 90f) % 360f;

                float currentAngle = 0f;
                for (int i = 0; i < dataList.size(); i++) {
                    float sweep = sectorAngles.get(i * 2 + 1);
                    if (angle >= currentAngle && angle <= currentAngle + sweep) {
                        onSliceClick(i);
                        return true;
                    }
                    currentAngle += sweep;
                }
            }
            onSliceClick(-1);
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void onSliceClick(int index) {
        if (selectedIndex != index) {
            selectedIndex = index;
            if (selectedIndex != -1) {
                CategoryExpense item = dataList.get(selectedIndex);
                centerTitle = item.getCategoryName();
                centerValue = String.format(Locale.CHINA, "¥%.2f", item.getAmount());
                startSelectionAnimation();
            } else {
                centerTitle = "总支出";
                centerValue = originalTotalValue;
            }
            invalidate();
        }
    }

    private float dp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    private float sp2px(float sp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics());
    }
}

