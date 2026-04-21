package com.example.greenfinance.presentation.bill.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.ImagePreprocessor;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.response.AnalyzedTransactionVo;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.OcrResponseVo;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.SystemConfigRepositoryImpl;
import com.example.greenfinance.presentation.bill.view.OcrResultConfirmActivity;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 自动监听系统截图服务
 */
public class ScreenshotObserverService extends Service {
    private static final String TAG = "ScreenshotObserver";
    private static final String CHANNEL_ID = "screenshot_observer_channel";
    private static final int NOTIFICATION_ID = 10022;

    private ContentObserver screenshotObserver;
    private TextRecognizer textRecognizer;
    private AiRepositoryImpl aiRepository;

    private HandlerThread workerThread;
    private Handler workerHandler;

    @Override
    public void onCreate() {
        super.onCreate();
        workerThread = new HandlerThread("screenshot_observer_worker");
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());

        textRecognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
        aiRepository = AiRepositoryImpl.getInstance();
        
        startInForeground();
        registerScreenshotObserver();
    }

    private void startInForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "截图监听服务", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(channel);
        }
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_photo_add)
                .setContentTitle("截图自动记账已开启")
                .setContentText("系统截图后将自动识别账单")
                .setOngoing(true)
                .build();
        startForeground(NOTIFICATION_ID, notification);
    }

    private void registerScreenshotObserver() {
        screenshotObserver = new ContentObserver(workerHandler) {
            @Override
            public void onChange(boolean selfChange, @Nullable Uri uri) {
                super.onChange(selfChange, uri);
                if (uri != null) {
                    handleNewImage(uri);
                } else {
                    handleNewImage(null);
                }
            }
        };

        getContentResolver().registerContentObserver(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                true,
                screenshotObserver
        );
        Log.d(TAG, "Screenshot observer registered on background thread");
    }

    private void handleNewImage(@Nullable Uri uri) {
        // 过滤非截图图片
        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_ADDED
        };

        // 如果 uri 为空，查询最近 10 秒内添加的图片
        String selection = null;
        String[] selectionArgs = null;
        if (uri == null) {
            selection = MediaStore.Images.Media.DATE_ADDED + " > ?";
            selectionArgs = new String[]{String.valueOf(System.currentTimeMillis() / 1000 - 10)};
            uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        }

        try (Cursor cursor = getContentResolver().query(uri, projection, selection, selectionArgs, MediaStore.Images.Media.DATE_ADDED + " DESC")) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                    int dataIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                    int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
                    int dateIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
                    
                    long id = cursor.getLong(idIndex);
                    String path = cursor.getString(dataIndex);
                    String name = cursor.getString(nameIndex);
                    long dateAdded = cursor.getLong(dateIndex);

                    // 验证是否是截图
                    if (isScreenshot(path, name)) {
                        // 验证时间戳，确保是刚刚生成的（10秒内）
                        long currentTime = System.currentTimeMillis() / 1000;
                        if (Math.abs(currentTime - dateAdded) <= 10) {
                            Log.d(TAG, "Valid screenshot detected: " + path + " (ID: " + id + ")");
                            Uri contentUri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
                            processScreenshot(contentUri);
                            break; // 处理一张即可，避免重复
                        }
                    }
                } while (cursor.moveToNext() && selection != null); // 如果是全局查询，遍历前几个；如果是单条 URI，只处理一条
            }
        } catch (Exception e) {
            Log.e(TAG, "Error querying media store", e);
        }
    }

    private boolean isScreenshot(String path, String name) {
        if (path == null || name == null) return false;
        String lowerPath = path.toLowerCase();
        String lowerName = name.toLowerCase();
        return lowerPath.contains("screenshot") || lowerName.contains("screenshot") 
                || lowerPath.contains("截屏") || lowerName.contains("截屏");
    }

    private final List<String> processedUris = new ArrayList<>();

    private boolean isAlreadyProcessed(Uri uri) {
        String uriStr = uri.toString();
        synchronized (processedUris) {
            if (processedUris.contains(uriStr)) {
                return true;
            }
            processedUris.add(uriStr);
            // 保持列表大小，避免内存泄漏
            if (processedUris.size() > 20) {
                processedUris.remove(0);
            }
            return false;
        }
    }

    private void processScreenshot(Uri uri) {
        // 使用单例存储已处理的 ID 或路径，防止重复触发
        if (isAlreadyProcessed(uri)) {
            return;
        }
        
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap == null) return;

            // 预处理图片
            Bitmap preprocessed = ImagePreprocessor.preprocessForOcr(bitmap);
            InputImage image = InputImage.fromBitmap(preprocessed, 0);

            Task<Text> task = textRecognizer.process(image);
            task.addOnSuccessListener(text -> {
                List<String> lines = extractLines(text);
                if (lines.isEmpty()) return;

                observeOnce(aiRepository.parseOcrLines(lines), response -> {
                    if (response != null && response.isSuccess() && response.getData() != null) {
                        OcrResponseVo ocrData = response.getData();
                        List<Bill> bills = ocrData.getBills();
                        
                        if (bills != null && !bills.isEmpty()) {
                            // 检查系统配置是否自动创建分类
                            SystemConfigRepositoryImpl configRepo = SystemConfigRepositoryImpl.getInstance();
                            observeOnce(configRepo.getConfigValue("autoCreateCategory"), configResp -> {
                                boolean autoCreate = false;
                                if (configResp != null && configResp.isSuccess() && configResp.getData() != null) {
                                    autoCreate = "1".equals(configResp.getData().trim());
                                }
                                
                                if (autoCreate) {
                                    // 如果 check 为 1，则自动提交
                                    for (Bill bill : bills) {
                                        submitBill(bill);
                                    }
                                } else {
                                    notifyUser(bills);
                                }
                            });
                        }
                    } else {
                        Log.e(TAG, "AI Parsing failed or returned empty data");
                        new Handler(Looper.getMainLooper()).post(() -> 
                            Toast.makeText(getApplicationContext(), "账单识别失败，请手动录入", Toast.LENGTH_SHORT).show()
                        );
                    }
                });
            }).addOnFailureListener(e -> {
                Log.e(TAG, "OCR Processing failed", e);
                new Handler(Looper.getMainLooper()).post(() -> 
                    Toast.makeText(getApplicationContext(), "文字识别失败", Toast.LENGTH_SHORT).show()
                );
            });

        } catch (Exception e) {
            Log.e(TAG, "Error processing screenshot", e);
        }
    }

    private void submitBill(Bill bill) {
        // 简单规范化
        if (bill.getBillTime() == null) bill.setBillTime(new java.util.Date());
        
        observeOnce(com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl.getInstance(this).saveBill(bill), resp -> {
            if (resp != null && resp.isSuccess()) {
                com.example.greenfinance.common.event.DataRefreshBus.notifyChanged();
            }
        });
    }

    private <T> void observeOnce(LiveData<T> liveData, Observer<T> observer) {
        if (liveData == null || observer == null) return;
        Observer<T> wrapper = new Observer<T>() {
            @Override
            public void onChanged(T t) {
                observer.onChanged(t);
                liveData.removeObserver(this);
            }
        };
        new Handler(Looper.getMainLooper()).post(() -> liveData.observeForever(wrapper));
    }

    private List<String> extractLines(Text visionText) {
        List<String> out = new ArrayList<>();
        // 获取所有文本行，并根据 Y 坐标和 X 坐标排序
        // 这有助于保持文本的逻辑阅读顺序 (自上而下，自左向右)
        List<Text.Line> allLines = new ArrayList<>();
        for (Text.TextBlock block : visionText.getTextBlocks()) {
            allLines.addAll(block.getLines());
        }

        // 简单排序：先 Y 后 X
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            allLines.sort((l1, l2) -> {
                int yDiff = l1.getBoundingBox().top - l2.getBoundingBox().top;
                if (Math.abs(yDiff) < 20) { // 如果在同一行高度范围内，则按 X 排序
                    return l1.getBoundingBox().left - l2.getBoundingBox().left;
                }
                return yDiff;
            });
        }

        for (Text.Line line : allLines) {
            String t = line.getText();
            if (t != null && !t.trim().isEmpty()) {
                out.add(t.trim());
            }
        }
        return out;
    }

    private void notifyUser(List<Bill> bills) {
        // 直接跳转到确认页面
        Intent intent = new Intent(this, OcrResultConfirmActivity.class);
        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(bills));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        
        Toast.makeText(this, "检测到新截图，已自动识别 " + bills.size() + " 笔账单", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (screenshotObserver != null) {
            getContentResolver().unregisterContentObserver(screenshotObserver);
        }
        if (textRecognizer != null) {
            textRecognizer.close();
        }
        if (workerThread != null) {
            workerThread.quitSafely();
        }
        Log.d(TAG, "Screenshot observer service destroyed");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
