package com.example.greenfinance.presentation.bill.view;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.ImagePreprocessor;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ScreenshotBillingActivity extends AppCompatActivity {
    
    private ImageView ivScreenshotPreview;
    private Button btnUploadScreenshot;
    private Button btnTakePhoto;
    private Button btnProcess;
    private View cardFloatingCapture; // 新增悬浮窗记账卡片
    
    private Bitmap selectedBitmap;
    private TextRecognizer textRecognizer;
    private AiRepositoryImpl aiRepository;

    private final ActivityResultLauncher<String> getContentLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), uri);
                            selectedBitmap = ImageDecoder.decodeBitmap(source);
                            // Ensure mutable for potential pre-processing
                            selectedBitmap = selectedBitmap.copy(Bitmap.Config.ARGB_8888, true);
                        } else {
                            // Fallback for older versions
                            selectedBitmap = getBitmapLegacy(uri);
                        }
                        ivScreenshotPreview.setImageBitmap(selectedBitmap);
                        btnProcess.setEnabled(true);
                    } catch (IOException e) {
                        Toast.makeText(this, "读取图片失败", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @SuppressWarnings("deprecation")
    private Bitmap getBitmapLegacy(Uri uri) throws IOException {
        return MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
    }

    private final ActivityResultLauncher<Void> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            bitmap -> {
                if (bitmap != null) {
                    selectedBitmap = bitmap;
                    ivScreenshotPreview.setImageBitmap(selectedBitmap);
                    btnProcess.setEnabled(true);
                }
            }
    );
    
    // 新增：悬浮窗记账服务启动请求
    private static final int REQUEST_CODE_START_CAPTURE = 1001;
    private final ActivityResultLauncher<Intent> startCaptureLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                    startFloatingCaptureProcess();
                } else {
                    Toast.makeText(this, "需要悬浮窗权限才能使用此功能", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screenshot_billing);
        
        textRecognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
        aiRepository = AiRepositoryImpl.getInstance();
        
        initViews();
        setupToolbar();
        setupListeners();
    }

    private void setupToolbar() {
        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }
    
    private void initViews() {
        ivScreenshotPreview = findViewById(R.id.iv_screenshot_preview);
        btnUploadScreenshot = findViewById(R.id.btn_upload_screenshot);
        btnTakePhoto = findViewById(R.id.btn_take_photo);
        btnProcess = findViewById(R.id.btn_process);
        cardFloatingCapture = findViewById(R.id.card_floating_capture); // 初始化悬浮窗记账卡片
        
        btnProcess.setEnabled(false); // 初始状态禁用，直到选择图片
    }
    
    private void setupListeners() {
        btnUploadScreenshot.setOnClickListener(v -> {
            getContentLauncher.launch("image/*");
        });
        
        btnTakePhoto.setOnClickListener(v -> {
            takePictureLauncher.launch(null);
        });
        
        btnProcess.setOnClickListener(v -> {
            if (selectedBitmap != null) {
                processImage(selectedBitmap);
            } else {
                Toast.makeText(this, "请先选择或拍摄图片", Toast.LENGTH_SHORT).show();
            }
        });
        
        // 新增：悬浮窗记账按钮点击事件
        cardFloatingCapture.setOnClickListener(v -> {
            checkAndStartFloatingCapture();
        });
    }
    
    private void processImage(Bitmap bitmap) {
        btnProcess.setEnabled(false);
        btnProcess.setText("正在识别...");
        
        // 1. 预处理图片：提高文字对比度，适配 ML Kit 最佳尺寸
        Bitmap preprocessed = ImagePreprocessor.preprocessForOcr(bitmap);
        
        // 2. 识别文字
        InputImage image = InputImage.fromBitmap(preprocessed, 0);
        Task<Text> task = textRecognizer.process(image);
        
        task.addOnSuccessListener(text -> {
            List<String> lines = extractLines(text);
            if (lines.isEmpty()) {
                Toast.makeText(this, "未识别到文字，请重试", Toast.LENGTH_SHORT).show();
                resetProcessButton();
                return;
            }
            
            btnProcess.setText("正在解析...");
            // 3. 将 OCR 识别出的原始行发送给后端 AI 进行语义解析
            aiRepository.parseOcrLines(lines).observe(this, response -> {
                resetProcessButton();
                if (response != null && response.isSuccess() && response.getData() != null && !response.getData().isEmpty()) {
                    List<Bill> bills = response.getData();
                    openConfirmActivity(bills);
                } else {
                    String errorMsg = response != null && response.getMessage() != null ? 
                            response.getMessage() : "解析失败，请重试";
                    Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            });
            
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "识别失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            resetProcessButton();
        });
    }
    
    private void resetProcessButton() {
        btnProcess.setEnabled(true);
        btnProcess.setText("开始智能识别");
    }
    
    private void openConfirmActivity(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) return;
        Intent intent = new Intent(this, OcrResultConfirmActivity.class);
        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(bills));
        startActivity(intent);
        finish();
    }
    
    // 新增：启动悬浮窗记账服务相关
    private void startFloatingCaptureProcess() {
        Intent intent = new Intent(this, ScreenCapturePermissionActivity.class);
        startActivity(intent);
        Toast.makeText(this, "正在开启悬浮窗记账...", Toast.LENGTH_SHORT).show();
        finish(); // 启动后关闭当前页面
    }
    
    // 新增：检查并启动悬浮窗记账
    private void checkAndStartFloatingCapture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.canDrawOverlays(this)) {
                startFloatingCaptureProcess();
            } else {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startCaptureLauncher.launch(intent);
            }
        } else {
            startFloatingCaptureProcess();
        }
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

    @Override
    public void finish() {
        super.finish();
    }
}