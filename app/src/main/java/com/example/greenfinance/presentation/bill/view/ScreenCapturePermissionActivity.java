package com.example.greenfinance.presentation.bill.view;

import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.presentation.bill.service.FloatingCaptureService;
import com.example.greenfinance.presentation.bill.service.ScreenshotObserverService;

/**
 * 屏幕截图权限申请 Activity
 */
public class ScreenCapturePermissionActivity extends AppCompatActivity {
    
    private final ActivityResultLauncher<Intent> screenCaptureLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    handleScreenCapturePermissionResult(result.getResultCode(), result.getData());
                } else {
                    Toast.makeText(this, "未授予截图权限", Toast.LENGTH_SHORT).show();
                }
                finish();
            }
    );
    
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 请求截屏权限
        requestScreenCapturePermission();
    }
    
    /**
     * 请求屏幕录制权限
     */
    private void requestScreenCapturePermission() {
        try {
            MediaProjectionManager mediaProjectionManager = 
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
            
            if (mediaProjectionManager != null) {
                Intent permissionIntent = mediaProjectionManager.createScreenCaptureIntent();
                screenCaptureLauncher.launch(permissionIntent);
            } else {
                Toast.makeText(this, "不支持屏幕截图", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "请求权限失败", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void handleScreenCapturePermissionResult(int resultCode, Intent data) {
        // 启动悬浮窗服务并传递权限信息
        Intent serviceIntent = new Intent(this, FloatingCaptureService.class);
        serviceIntent.putExtra(FloatingCaptureService.EXTRA_RESULT_CODE, resultCode);
        serviceIntent.putExtra(FloatingCaptureService.EXTRA_RESULT_DATA, data);
        
        try {
            startService(serviceIntent);
            
            // 启动截图监听服务
            Intent observerIntent = new Intent(this, ScreenshotObserverService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(observerIntent);
            } else {
                startService(observerIntent);
            }
            
            Toast.makeText(this, "悬浮截图与监听已启动", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "启动服务失败", Toast.LENGTH_SHORT).show();
        }
    }
}
