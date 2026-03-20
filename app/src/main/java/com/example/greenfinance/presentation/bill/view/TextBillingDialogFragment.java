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
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class TextBillingDialogFragment extends DialogFragment {

    private long selectedDateUtcMillis = MaterialDatePicker.todayInUtcMilliseconds();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 使用对话框布局
        View view = inflater.inflate(R.layout.dialog_text_billing, container, false);
        initViews(view);
        return view;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // 创建自定义对话框
        return new Dialog(requireContext(), getTheme());
    }
    
    @Override
    public void onStart() {
        super.onStart();
        // 设置对话框的宽度
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void initViews(View view) {
        // 初始化视图组件
        TextInputEditText etTextInput = view.findViewById(R.id.et_text_input);
        ImageView ivCalendar = view.findViewById(R.id.iv_calendar);
        TextView tvSelectedDate = view.findViewById(R.id.tv_selected_date);
        Button btnConfirm = view.findViewById(R.id.btn_confirm);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        // 检查视图是否为空
        if (btnConfirm == null || btnCancel == null || ivCalendar == null) {
            return;
        }

        MaterialCardView cardDatePicker = view.findViewById(R.id.card_date_picker);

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
                aiRepository.parseText(inputText, billTime).observe(getViewLifecycleOwner(), response -> {
                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("确定");
                    
                    if (response != null && response.isSuccess() && response.getData() != null) {
                        Bill parsedBill = response.getData();
                        // 导航到确认界面
                        Intent intent = new Intent(requireContext(), OcrResultConfirmActivity.class);
                        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(parsedBill));
                        startActivity(intent);
                        dismiss();
                    } else {
                        String errorMsg = response != null && response.getMessage() != null ? 
                                response.getMessage() : "解析失败，请重试或检查网络";
                        Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        btnCancel.setOnClickListener(v -> {
            dismiss(); // 关闭对话框
        });

        View.OnClickListener openDatePicker = v -> showDatePicker(tvSelectedDate);
        ivCalendar.setOnClickListener(openDatePicker);
        if (tvSelectedDate != null) {
            tvSelectedDate.setOnClickListener(openDatePicker);
        }
        if (cardDatePicker != null) {
            cardDatePicker.setOnClickListener(openDatePicker);
        }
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
