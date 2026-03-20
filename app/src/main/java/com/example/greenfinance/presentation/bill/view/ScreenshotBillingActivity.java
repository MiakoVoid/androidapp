package com.example.greenfinance.presentation.bill.view;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.example.greenfinance.common.util.ImagePreprocessor;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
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
    private TextView tvSelectedDate;
    
    private Bitmap selectedBitmap;
    private TextRecognizer textRecognizer;
    private AiRepositoryImpl aiRepository;

    private final ActivityResultLauncher<String> getContentLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                        ivScreenshotPreview.setImageBitmap(selectedBitmap);
                        btnProcess.setEnabled(true);
                    } catch (IOException e) {
                        Toast.makeText(this, "读取图片失败", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screenshot_billing);
        
        textRecognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
        aiRepository = AiRepositoryImpl.getInstance();
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        ivScreenshotPreview = findViewById(R.id.iv_screenshot_preview);
        btnUploadScreenshot = findViewById(R.id.btn_upload_screenshot);
        btnTakePhoto = findViewById(R.id.btn_take_photo);
        btnProcess = findViewById(R.id.btn_process);
        tvSelectedDate = findViewById(R.id.tv_selected_date);
        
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
    }
    
    private void processImage(Bitmap bitmap) {
        btnProcess.setEnabled(false);
        btnProcess.setText("正在识别...");
        
        // 预处理图片，提高 OCR 识别率
        Bitmap preprocessed = ImagePreprocessor.preprocessForOcr(bitmap);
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
            aiRepository.parseOcrLines(lines).observe(this, response -> {
                resetProcessButton();
                if (response != null && response.isSuccess() && response.getData() != null && !response.getData().isEmpty()) {
                    Bill bill = response.getData().get(0);
                    openConfirmActivity(bill);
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
        btnProcess.setText("处理截图");
    }
    
    private void openConfirmActivity(Bill bill) {
        Intent intent = new Intent(this, OcrResultConfirmActivity.class);
        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(bill));
        startActivity(intent);
        finish();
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