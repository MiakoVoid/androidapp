package com.example.greenfinance.presentation.bill.view;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.SystemConfigRepositoryImpl;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TextBillingDialogFragment extends DialogFragment {

    private long selectedDateUtcMillis = MaterialDatePicker.todayInUtcMilliseconds();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.GreenFinanceDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 使用对话框布局
        return inflater.inflate(R.layout.dialog_text_billing, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            android.view.Window window = getDialog().getWindow();
            android.view.WindowManager.LayoutParams params = window.getAttributes();
            
            int width;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                android.view.WindowMetrics windowMetrics = window.getWindowManager().getCurrentWindowMetrics();
                android.graphics.Rect bounds = windowMetrics.getBounds();
                width = bounds.width();
            } else {
                android.util.DisplayMetrics displayMetrics = new android.util.DisplayMetrics();
                window.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
                width = displayMetrics.widthPixels;
            }
            
            // 设置对话框宽度为屏幕的90%，但不超过500dp
            int maxWidth = (int) (width * 0.9);
            if (maxWidth > dpToPx(500)) {
                maxWidth = dpToPx(500);
            }
            params.width = maxWidth;
            params.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
            params.gravity = android.view.Gravity.CENTER;
            window.setAttributes(params);
        }
    }
    
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void initViews(View view) {
        // 初始化视图组件
        TextInputEditText etTextInput = view.findViewById(R.id.et_text_input);
        TextView tvSelectedDate = view.findViewById(R.id.tv_selected_date);
        Button btnConfirm = view.findViewById(R.id.btn_confirm);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        MaterialCardView cardDatePicker = view.findViewById(R.id.card_date_picker);

        // 检查视图是否为空
        if (btnConfirm == null || btnCancel == null || tvSelectedDate == null) {
            return;
        }

        AiRepositoryImpl aiRepository = AiRepositoryImpl.getInstance();
        updateSelectedDateText(tvSelectedDate);

        // 设置事件监听器
        btnConfirm.setOnClickListener(v -> {
            if (etTextInput != null && etTextInput.getText() != null) {
                String inputText = etTextInput.getText().toString().trim();
                if (inputText.isEmpty()) {
                    Toast.makeText(requireContext(), "请输入记账信息", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                btnConfirm.setEnabled(false);
                btnConfirm.setText("处理中...");
                
                String billTime = toBillDateString(selectedDateUtcMillis);
                // 默认不是预计支出，可以根据 UI 增加开关支持
                aiRepository.parseText(inputText, billTime, false).observe(getViewLifecycleOwner(), response -> {
                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("开始解析");
                    
                    if (response != null && response.isSuccess() && response.getData() != null && !response.getData().isEmpty()) {
                        List<Bill> parsedBills = response.getData();
                        
                        // 使用 SystemConfigRepositoryImpl 获取 "check" 配置（已包含本地缓存逻辑）
                        SystemConfigRepositoryImpl.getInstance().getConfigValue("check").observe(getViewLifecycleOwner(), configResp -> {
                            String checkValue = "1"; // 默认开启校验
                            if (configResp != null && configResp.isSuccess() && configResp.getData() != null) {
                                checkValue = configResp.getData().trim();
                            }
                            
                            if ("1".equals(checkValue)) {
                                // 如果为1，跳转到确认界面（支持多账单）
                                navigateToConfirm(parsedBills);
                            } else {
                                // 如果不为1，直接批量保存并结束
                                saveBillsDirectly(parsedBills);
                            }
                        });
                    } else {
                        String errorMsg = response != null && response.getMessage() != null ? 
                                response.getMessage() : "解析失败，请重试或检查网络";
                        Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        btnCancel.setOnClickListener(v -> dismiss());

        if (cardDatePicker != null) {
            cardDatePicker.setOnClickListener(v -> {
                MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                        .setTitleText("选择记账日期")
                        .setSelection(selectedDateUtcMillis)
                        .build();

                datePicker.addOnPositiveButtonClickListener(selection -> {
                    selectedDateUtcMillis = selection;
                    updateSelectedDateText(tvSelectedDate);
                });

                datePicker.show(getChildFragmentManager(), "DATE_PICKER");
            });
        }
    }

    private void navigateToConfirm(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) return;
        Intent intent = new Intent(requireContext(), OcrResultConfirmActivity.class);
        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(bills));
        startActivity(intent);
        dismiss();
    }

    private void saveBillsDirectly(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) return;
        
        BillRepositoryImpl repository = BillRepositoryImpl.getInstance(requireContext());
        // 简单处理：循环保存或使用批量保存接口
        for (Bill bill : bills) {
            repository.saveBill(bill).observe(getViewLifecycleOwner(), response -> {
                if (response != null && response.isSuccess()) {
                    DataRefreshBus.notifyChanged();
                }
            });
        }
        Toast.makeText(requireContext(), "已成功记录 " + bills.size() + " 笔账单", Toast.LENGTH_SHORT).show();
        dismiss();
    }

    private void showDatePicker(@Nullable TextView tvSelectedDate) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("选择记账日期")
                .setSelection(selectedDateUtcMillis)
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null) {
                return;
            }
            selectedDateUtcMillis = selection;
            updateSelectedDateText(tvSelectedDate);
        });

        picker.show(getParentFragmentManager(), "text_billing_date_picker");
    }

    private void updateSelectedDateText(@Nullable TextView tvSelectedDate) {
        if (tvSelectedDate == null) {
            return;
        }
        String selected = toBillDateString(selectedDateUtcMillis);
        String today = toBillDateString(MaterialDatePicker.todayInUtcMilliseconds());
        tvSelectedDate.setText(selected != null && selected.equals(today) ? "今天" : selected);
    }

    @Nullable
    private String toBillDateString(long utcMillis) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            return sdf.format(new Date(utcMillis));
        } catch (Exception e) {
            return null;
        }
    }
}
