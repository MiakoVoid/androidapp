package com.example.greenfinance.presentation.bill.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.common.event.OcrResultBus;
import com.example.greenfinance.common.util.ImagePreprocessor;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.ProfileRepositoryImpl;
import com.example.greenfinance.presentation.bill.view.OcrLoadingActivity;
import com.example.greenfinance.presentation.bill.view.OcrResultConfirmActivity;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class FloatingCaptureService extends Service {

    public static final String EXTRA_RESULT_CODE = "result_code";
    public static final String EXTRA_RESULT_DATA = "result_data";

    private static final String CHANNEL_ID = "floating_capture";
    private static final int NOTIFICATION_ID = 10021;

    private WindowManager windowManager;
    private View floatingView;
    private WindowManager.LayoutParams floatingParams;
    private View loadingView;
    private WindowManager.LayoutParams loadingParams;

    private HandlerThread workerThread;
    private Handler workerHandler;

    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;

    private TextRecognizer textRecognizer;
    private AiRepositoryImpl aiRepository;
    private BillRepositoryImpl billRepository;

    private volatile boolean capturing = false;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        workerThread = new HandlerThread("floating_capture_worker");
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());

        textRecognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
        aiRepository = AiRepositoryImpl.getInstance();
        billRepository = BillRepositoryImpl.getInstance(this);

        startInForeground();
        showFloatingButton();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra(EXTRA_RESULT_CODE) && intent.hasExtra(EXTRA_RESULT_DATA)) {
            int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0);
            Intent data;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                data = intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent.class);
            } else {
                data = intent.getParcelableExtra(EXTRA_RESULT_DATA);
            }
            if (data != null) {
                setupMediaProjection(resultCode, data);
            }
        }
        return START_STICKY;
    }

    private void startInForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "悬浮截图记账", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(channel);
        }
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_photo_add)
                .setContentTitle("悬浮截图记账已开启")
                .setContentText("点击悬浮按钮即可截图识别记账")
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    @SuppressWarnings("deprecation")
    private void showFloatingButton() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "请授予悬浮窗权限", Toast.LENGTH_SHORT).show();
            stopSelf();
            return;
        }
        if (floatingView != null) {
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(new ContextThemeWrapper(this, R.style.Theme_GreenFinance));
        floatingView = inflater.inflate(R.layout.view_floating_capture, null, false);

        int type;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            type = WindowManager.LayoutParams.TYPE_PHONE;
        }

        floatingParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
        );
        floatingParams.gravity = android.view.Gravity.TOP | android.view.Gravity.START;
        floatingParams.x = 16;
        floatingParams.y = 260;

        floatingView.setOnTouchListener(new View.OnTouchListener() {
            private int lastX;
            private int lastY;
            private float downX;
            private float downY;
            private boolean dragging;
            private long lastClickTime = 0;
            private static final int DOUBLE_CLICK_TIMEOUT = 300;
            private static final int LONG_PRESS_TIMEOUT = 800;
            private final Handler clickHandler = new Handler(getMainLooper());
            private Runnable singleClickRunnable;
            private Runnable longPressRunnable;
            private boolean isLongPressed = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dragging = false;
                        isLongPressed = false;
                        lastX = floatingParams.x;
                        lastY = floatingParams.y;
                        downX = event.getRawX();
                        downY = event.getRawY();

                        // 开启长按计时
                        longPressRunnable = () -> {
                            isLongPressed = true;
                            performExitFeedback();
                            stopSelf();
                        };
                        clickHandler.postDelayed(longPressRunnable, LONG_PRESS_TIMEOUT);
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - downX);
                        int dy = (int) (event.getRawY() - downY);
                        if (!dragging && (Math.abs(dx) > 10 || Math.abs(dy) > 10)) {
                            dragging = true;
                            // 拖动时取消长按计时
                            if (longPressRunnable != null) {
                                clickHandler.removeCallbacks(longPressRunnable);
                                longPressRunnable = null;
                            }
                            // 拖动时取消待执行的单击
                            if (singleClickRunnable != null) {
                                clickHandler.removeCallbacks(singleClickRunnable);
                                singleClickRunnable = null;
                            }
                        }
                        if (dragging) {
                            floatingParams.x = lastX + dx;
                            floatingParams.y = lastY + dy;
                            try {
                                windowManager.updateViewLayout(floatingView, floatingParams);
                            } catch (Exception ignored) {
                            }
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        // 取消长按计时
                        if (longPressRunnable != null) {
                            clickHandler.removeCallbacks(longPressRunnable);
                            longPressRunnable = null;
                        }

                        if (!dragging && !isLongPressed) {
                            long currentTime = System.currentTimeMillis();
                            if (currentTime - lastClickTime < DOUBLE_CLICK_TIMEOUT) {
                                // 双击：取消待执行的单击任务，执行退出
                                if (singleClickRunnable != null) {
                                    clickHandler.removeCallbacks(singleClickRunnable);
                                    singleClickRunnable = null;
                                }
                                performExitFeedback();
                                stopSelf();
                            } else {
                                // 单击：延迟执行，给双击留出时间
                                singleClickRunnable = () -> {
                                    triggerCapture();
                                    singleClickRunnable = null;
                                };
                                clickHandler.postDelayed(singleClickRunnable, DOUBLE_CLICK_TIMEOUT);
                            }
                            lastClickTime = currentTime;
                        }
                        return true;

                    case MotionEvent.ACTION_CANCEL:
                        if (longPressRunnable != null) {
                            clickHandler.removeCallbacks(longPressRunnable);
                            longPressRunnable = null;
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });

        windowManager.addView(floatingView, floatingParams);
    }

    private void setupMediaProjection(int resultCode, Intent data) {
        workerHandler.post(() -> {
            try {
                // Android 14+ 必须在获取 MediaProjection 对象之前，先将服务类型升级为 MEDIA_PROJECTION
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Notification notification = new NotificationCompat.Builder(FloatingCaptureService.this, CHANNEL_ID)
                            .setSmallIcon(R.drawable.ic_photo_add)
                            .setContentTitle("正在截屏识别")
                            .setOngoing(true)
                            .build();
                    startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
                }

                MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                MediaProjection projection = mpm.getMediaProjection(resultCode, data);
                if (projection == null) {
                    android.util.Log.e("FloatingCapture", "Failed to get MediaProjection: projection is null");
                    return;
                }
                if (mediaProjection != null) {
                    mediaProjection.stop();
                }
                
                mediaProjection = projection;
                // Android 14 要求在 createVirtualDisplay 之前注册 Callback
                mediaProjection.registerCallback(new MediaProjection.Callback() {
                    @Override
                    public void onStop() {
                        super.onStop();
                        if (mediaProjection == projection) {
                            teardownVirtualDisplay();
                            mediaProjection = null;
                        }
                    }
                }, workerHandler);
                
                // Android 14+ 限制：一个 MediaProjection 实例只能调用一次 createVirtualDisplay
                // 因此我们必须保持 VirtualDisplay 常驻，而不是每次截图时销毁重建
                setupVirtualDisplay();
            } catch (Exception e) {
                android.util.Log.e("FloatingCapture", "Error setting up MediaProjection", e);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void setupVirtualDisplay() {
        int width;
        int height;
        int density;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.view.WindowMetrics windowMetrics = windowManager.getCurrentWindowMetrics();
            android.graphics.Rect bounds = windowMetrics.getBounds();
            width = bounds.width();
            height = bounds.height();
            density = getResources().getConfiguration().densityDpi;
        } else {
            DisplayMetrics metrics = new DisplayMetrics();
            windowManager.getDefaultDisplay().getRealMetrics(metrics);
            width = metrics.widthPixels;
            height = metrics.heightPixels;
            density = metrics.densityDpi;
        }

        if (imageReader != null) {
            try {
                imageReader.close();
            } catch (Exception ignored) {
            }
        }
        
        // 使用 2 个缓冲区以确保 acquireLatestImage 始终能拿到最新帧
        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
        imageReader.setOnImageAvailableListener(reader -> {
            // 关键：无论是否在截图，都必须处理（并关闭）最新帧，否则会阻塞系统缓冲区
            Image image = null;
            try {
                image = reader.acquireLatestImage();
                if (image != null && capturing) {
                    capturing = false; // 成功拿到一帧后立即重置标志位
                    Bitmap bitmap = imageToBitmap(image);
                    if (bitmap != null) {
                        handleCapturedBitmap(bitmap);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("FloatingCapture", "Error acquiring image", e);
            } finally {
                if (image != null) {
                    image.close();
                }
            }
        }, workerHandler);

        try {
            if (virtualDisplay != null) {
                virtualDisplay.release();
            }
            virtualDisplay = mediaProjection.createVirtualDisplay(
                    "floating_capture",
                    width,
                    height,
                    density,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    imageReader.getSurface(),
                    null,
                    workerHandler
            );
        } catch (Exception e) {
            android.util.Log.e("FloatingCapture", "Error creating VirtualDisplay", e);
        }
    }

    private void triggerCapture() {
        if (mediaProjection == null || virtualDisplay == null) {
            Intent intent = new Intent(this, com.example.greenfinance.presentation.bill.view.ScreenCapturePermissionActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            return;
        }
        if (capturing) {
            return;
        }

        // 1. 隐藏悬浮球，避免它出现在截屏中
        if (floatingView != null) {
            floatingView.setVisibility(View.INVISIBLE);
        }

        // 2. 延迟 50ms 确保悬浮球已从屏幕消失，然后开始捕捉
        new Handler(getMainLooper()).postDelayed(() -> {
            capturing = true;
            performCaptureFeedback();
            // 增加超时保护，防止一直处于捕捉状态，并在超时后恢复显示
            workerHandler.postDelayed(() -> {
                if (capturing) {
                    capturing = false;
                    showFloatingButtonIfHidden();
                    OcrResultBus.postError("截图超时，请重试");
                }
            }, 5000); // 截图超时增加到 5s
        }, 50);
    }

    private void showFloatingButtonIfHidden() {
        new Handler(getMainLooper()).post(() -> {
            hideLoading();
            if (floatingView != null) {
                floatingView.setVisibility(View.VISIBLE);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void showLoading() {
        new Handler(getMainLooper()).post(() -> {
            if (loadingView != null) return;
            
            LayoutInflater inflater = LayoutInflater.from(new ContextThemeWrapper(this, R.style.Theme_GreenFinance));
            loadingView = inflater.inflate(R.layout.view_floating_loading, null);
            
            loadingParams = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                            WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT
            );
            loadingParams.gravity = android.view.Gravity.CENTER;
            
            try {
                windowManager.addView(loadingView, loadingParams);
            } catch (Exception ignored) {}
        });
    }

    private void hideLoading() {
        new Handler(getMainLooper()).post(() -> {
            if (loadingView != null) {
                try {
                    windowManager.removeView(loadingView);
                } catch (Exception ignored) {}
                loadingView = null;
            }
        });
    }

    private void performCaptureFeedback() {
        vibrate(50);
        showScreenFlash();
        showLoading();
    }

    @SuppressWarnings("deprecation")
    private void showScreenFlash() {
        final View flashView = new View(this);
        flashView.setBackgroundColor(0x80FFFFFF); // 半透明白色
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        try {
            windowManager.addView(flashView, params);
            new Handler(getMainLooper()).postDelayed(() -> {
                try {
                    windowManager.removeView(flashView);
                } catch (Exception ignored) {}
            }, 100);
        } catch (Exception ignored) {}
    }

    private void performExitFeedback() {
        showToast("已退出悬浮截图记账");
        vibrate(100);
    }

    @SuppressWarnings("deprecation")
    private void vibrate(long duration) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            if (vibratorManager != null) {
                vibratorManager.getDefaultVibrator().vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } else {
            Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(duration);
                }
            }
        }
    }

    private void teardownVirtualDisplay() {
        if (virtualDisplay != null) {
            try {
                virtualDisplay.release();
            } catch (Exception ignored) {
            }
            virtualDisplay = null;
        }
        if (imageReader != null) {
            try {
                imageReader.close();
            } catch (Exception ignored) {
            }
            imageReader = null;
        }
    }

    private void handleCapturedBitmap(Bitmap bitmap) {
        // 截图成功后，确保恢复悬浮球显示，并隐藏浮动加载
        showFloatingButtonIfHidden();
        
        // 立即跳转回 App 显示加载界面
        Intent loadingIntent = new Intent(this, OcrLoadingActivity.class);
        loadingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loadingIntent);
        
        Bitmap processed = ImagePreprocessor.preprocessForOcr(bitmap);
        if (processed == null) {
            OcrResultBus.postError("图片处理失败，请重试");
            return;
        }

        InputImage image = InputImage.fromBitmap(processed, 0);
        Task<Text> task = textRecognizer.process(image);
        task.addOnSuccessListener(text -> {
            List<String> lines = new ArrayList<>();
            for (Text.TextBlock block : text.getTextBlocks()) {
                for (Text.Line line : block.getLines()) {
                    lines.add(line.getText());
                }
            }
            if (lines.isEmpty()) {
                OcrResultBus.postError("未识别到文字，请确保屏幕内容清晰");
                return;
            }
            
            // 打印识别到的文字，方便调试
            android.util.Log.d("FloatingCapture", "OCR Lines: " + lines);
            
            aiRepository.parseOcrLines(lines).observeForever(response -> {
                if (response != null && response.isSuccess() && response.getData() != null && !response.getData().isEmpty()) {
                    List<Bill> bills = response.getData();
                    
                    // 打印解析后的账单 JSON，方便调试
                    String billsJson = ApiClient.getGson().toJson(bills);
                    android.util.Log.d("FloatingCapture", "Parsed Bills JSON: " + billsJson);
                    
                    for (Bill bill : bills) {
                        normalizeBill(bill);
                    }
                    
                    // 将结果推送到总线，Loading 界面会自动跳转
                    OcrResultBus.postResult(bills);
                } else {
                    String msg = (response != null && response.getMessage() != null) ? response.getMessage() : "识别失败，请重试";
                    OcrResultBus.postError(msg);
                }
            });
        }).addOnFailureListener(e -> {
            OcrResultBus.postError("OCR 识别出错");
        });
    }

    private void submitBill(Bill bill) {
        observeOnce(billRepository.saveBill(bill), resp -> {
            if (resp != null && resp.isSuccess()) {
                DataRefreshBus.notifyChanged();
                showToast("已自动记账");
            } else {
                showToast("提交失败，请重试");
            }
        });
    }

    private <T> void observeOnce(LiveData<T> liveData, Observer<T> observer) {
        if (liveData == null || observer == null) {
            return;
        }
        Observer<T> wrapper = new Observer<T>() {
            @Override
            public void onChanged(T t) {
                observer.onChanged(t);
                liveData.removeObserver(this);
            }
        };
        new Handler(getMainLooper()).post(() -> liveData.observeForever(wrapper));
    }

    private void openConfirm(Bill bill) {
        // 直接跳转到确认页面
        Intent intent = new Intent(this, OcrResultConfirmActivity.class);
        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(bill));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        
        showToast("悬浮截图识别成功");
    }

    private Bill normalizeBill(Bill bill) {
        if (bill == null) {
            return null;
        }
        if (bill.getAmount() == null && bill.getOriginalAmount() != null) {
            bill.setAmount(bill.getOriginalAmount());
        }
        if (bill.getType() != 1 && bill.getType() != 2) {
            bill.setType(1);
        }
        if (bill.getBillTime() == null) {
            bill.setBillTime(new java.util.Date());
        }
        return bill;
    }

    private List<String> extractLines(Text visionText) {
        List<String> out = new ArrayList<>();
        if (visionText == null) {
            return out;
        }
        for (Text.TextBlock block : visionText.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                String t = line.getText();
                if (t != null && !t.trim().isEmpty()) {
                    out.add(t.trim());
                }
            }
        }
        if (out.isEmpty()) {
            String text = visionText.getText();
            if (text != null) {
                String[] split = text.split("\\n");
                for (String s : split) {
                    if (s != null && !s.trim().isEmpty()) {
                        out.add(s.trim());
                    }
                }
            }
        }
        return out;
    }

    private Bitmap imageToBitmap(Image image) {
        Image.Plane[] planes = image.getPlanes();
        if (planes == null || planes.length == 0) {
            return null;
        }
        ByteBuffer buffer = planes[0].getBuffer();
        int pixelStride = planes[0].getPixelStride();
        int rowStride = planes[0].getRowStride();
        int rowPadding = rowStride - pixelStride * image.getWidth();
        Bitmap bitmap = Bitmap.createBitmap(
                image.getWidth() + rowPadding / pixelStride,
                image.getHeight(),
                Bitmap.Config.ARGB_8888
        );
        bitmap.copyPixelsFromBuffer(buffer);
        return Bitmap.createBitmap(bitmap, 0, 0, image.getWidth(), image.getHeight());
    }

    private void showToast(String msg) {
        new Handler(getMainLooper()).post(() -> Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) {
            try {
                windowManager.removeView(floatingView);
            } catch (Exception ignored) {
            }
            floatingView = null;
        }
        teardownVirtualDisplay();
        if (mediaProjection != null) {
            try {
                mediaProjection.stop();
            } catch (Exception ignored) {
            }
            mediaProjection = null;
        }
        if (workerThread != null) {
            workerThread.quitSafely();
            workerThread = null;
        }
        workerHandler = null;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
