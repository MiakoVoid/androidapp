package com.example.greenfinance.presentation.bill.view;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.response.AnalyzedTransactionVo;
import com.example.greenfinance.data.repository.repositoryImpl.AiRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.ExpectedExpenseRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.SystemConfigRepositoryImpl;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TextBillingDialogFragment extends DialogFragment {

    private final Calendar calendar = Calendar.getInstance();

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
            if (maxWidth > dpToPx()) {
                maxWidth = dpToPx();
            }
            params.width = maxWidth;
            params.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
            params.gravity = android.view.Gravity.CENTER;
            window.setAttributes(params);
        }
    }
    
    private int dpToPx() {
        return (int) (500 * getResources().getDisplayMetrics().density);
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
                
                String billTime = toBillDateString(calendar.getTimeInMillis());
                // 使用新的 parseText 接口
                aiRepository.parseText(inputText, billTime).observe(getViewLifecycleOwner(), response -> {
                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("开始解析");
                    
                    if (response != null && response.isSuccess() && response.getData() != null && !response.getData().isEmpty()) {
                        // 支持解析出多笔账单，循环处理
                        List<Bill> normalBills = new ArrayList<>();
                        List<ExpectedExpense> expectedExpenses = new ArrayList<>();

                        for (AnalyzedTransactionVo result : response.getData()) {
                            if (Boolean.TRUE.equals(result.getIsExpected())) {
                                // 处理预计支出项
                                ExpectedExpense expense = new ExpectedExpense();
                                expense.setAmount(result.getAmount());
                                expense.setMerchant(result.getMerchant());
                                expense.setRemark(result.getRemark());
                                expense.setCategoryName(result.getCategoryName());
                                expense.setCategoryId(result.getCategoryId() != null ? result.getCategoryId() : 0);
                                expense.setSubCategoryId(result.getSubCategoryId());
                                expense.setDueDate(calendar.getTime());
                                expense.setType(result.getType() != null ? result.getType() : 1);
                                expense.setCreateTime(new Date());
                                expense.setUpdateTime(new Date());
                                expectedExpenses.add(expense);
                            } else {
                                // 处理普通账单
                                Bill bill = new Bill();
                                bill.setAmount(result.getAmount());
                                bill.setMerchant(result.getMerchant());
                                bill.setRemark(result.getRemark());
                                bill.setCategoryName(result.getCategoryName());
                                bill.setCategoryId(result.getCategoryId());
                                bill.setSubCategoryId(result.getSubCategoryId());
                                bill.setType(BillType.fromInt(result.getType()));
                                bill.setBillTime(calendar.getTime());
                                bill.setCreateTime(new Date());
                                bill.setUpdateTime(new Date());
                                normalBills.add(bill);
                            }
                        }

                        // 获取配置值并统一处理
                        SystemConfigRepositoryImpl.getInstance().getConfigValue("check").observe(getViewLifecycleOwner(), configResp -> {
                            String checkValue = "1"; // 默认开启校验
                            if (configResp != null && configResp.isSuccess() && configResp.getData() != null) {
                                checkValue = configResp.getData().trim();
                            }

                            boolean isCheckEnabled = "1".equals(checkValue);

                            // 处理预计支出
                            if (!expectedExpenses.isEmpty()) {
                                if (isCheckEnabled) {
                                    navigateToExpectedExpenseConfirm(expectedExpenses);
                                } else {
                                    saveExpectedExpenses(expectedExpenses);
                                }
                            }

                            // 处理普通账单
                            if (!normalBills.isEmpty()) {
                                // 检查是否所有账单都有分类ID
                                boolean allHaveCategory = true;
                                for (Bill b : normalBills) {
                                    if (b.getCategoryId() == null) {
                                        allHaveCategory = false;
                                        break;
                                    }
                                }

                                if (isCheckEnabled || !allHaveCategory) {
                                    // 如果开启了校验，或者有账单缺少分类ID，跳转到确认界面
                                    if (!allHaveCategory && !isCheckEnabled) {
                                        Toast.makeText(requireContext(), "部分账单分类识别不明确，请核对", Toast.LENGTH_SHORT).show();
                                    }
                                    navigateToConfirm(normalBills);
                                } else {
                                    // 如果不为1且所有账单都有分类ID，直接保存并结束
                                    saveBillsDirectly(normalBills);
                                }
                            }

                            // 无论如何，处理完后关闭当前弹窗（如果是跳转到确认界面，弹窗也该消失了）
                            if (!expectedExpenses.isEmpty() || !normalBills.isEmpty()) {
                                hideKeyboard();
                                dismiss();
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

        btnCancel.setOnClickListener(v -> {
            hideKeyboard();
            dismiss();
        });

        if (cardDatePicker != null) {
            cardDatePicker.setOnClickListener(v -> showDateTimePicker(tvSelectedDate));
        }
    }

    private void showDateTimePicker(@Nullable TextView tvSelectedDate) {
        View view = getLayoutInflater().inflate(R.layout.dialog_datetime_picker, null);
        AlertDialog dialog = new AlertDialog.Builder(requireContext(), R.style.GreenFinanceDialog)
                .setView(view)
                .create();

        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        DatePicker datePicker = view.findViewById(R.id.date_picker);
        TimePicker timePicker = view.findViewById(R.id.time_picker);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnConfirm = view.findViewById(R.id.btn_confirm);

        // 初始化选择器
        datePicker.init(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH), null);
        timePicker.setIs24HourView(true);
        timePicker.setHour(calendar.get(Calendar.HOUR_OF_DAY));
        timePicker.setMinute(calendar.get(Calendar.MINUTE));

        // 标签切换逻辑
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    datePicker.setVisibility(View.VISIBLE);
                    timePicker.setVisibility(View.GONE);
                } else {
                    datePicker.setVisibility(View.GONE);
                    timePicker.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            calendar.set(Calendar.YEAR, datePicker.getYear());
            calendar.set(Calendar.MONTH, datePicker.getMonth());
            calendar.set(Calendar.DAY_OF_MONTH, datePicker.getDayOfMonth());
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
            calendar.set(Calendar.MINUTE, timePicker.getMinute());
            calendar.set(Calendar.SECOND, 0);
            updateSelectedDateText(tvSelectedDate);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void navigateToConfirm(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) return;
        hideKeyboard();
        Intent intent = new Intent(requireContext(), OcrResultConfirmActivity.class);
        intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, ApiClient.getGson().toJson(bills));
        startActivity(intent);
    }

    private void navigateToExpectedExpenseConfirm(List<ExpectedExpense> expenses) {
        if (expenses == null || expenses.isEmpty()) return;
        hideKeyboard();
        Intent intent = new Intent(requireContext(), ExpectedExpenseConfirmActivity.class);
        intent.putExtra(ExpectedExpenseConfirmActivity.EXTRA_EXPECTED_EXPENSE_JSON, ApiClient.getGson().toJson(expenses));
        startActivity(intent);
    }

    private void saveBillsDirectly(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) return;
        
        BillRepositoryImpl repository = BillRepositoryImpl.getInstance(requireContext());
        int total = bills.size();
        final int[] successCount = {0};
        
        for (Bill bill : bills) {
            repository.saveBill(bill).observe(getViewLifecycleOwner(), response -> {
                if (response != null && response.isSuccess()) {
                    successCount[0]++;
                    if (successCount[0] == total) {
                        Toast.makeText(requireContext(), "批量保存成功", Toast.LENGTH_SHORT).show();
                        DataRefreshBus.notifyChanged();
                        hideKeyboard();
                        dismiss();
                    }
                }
            });
        }
    }

    private void hideKeyboard() {
        View view = getView();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private void saveExpectedExpenses(List<ExpectedExpense> expenses) {
        ExpectedExpenseRepositoryImpl repository = ExpectedExpenseRepositoryImpl.getInstance(requireContext());
        for (ExpectedExpense expense : expenses) {
            repository.createExpectedExpense(expense).observe(getViewLifecycleOwner(), response -> {
                if (response != null && response.isSuccess()) {
                    // 发送刷新通知，让报表或列表页面感知到预计支出的增加
                    DataRefreshBus.notifyChanged();
                }
            });
        }
        Toast.makeText(requireContext(), "已成功创建 " + expenses.size() + " 条预计支出", Toast.LENGTH_SHORT).show();
    }

    private void updateSelectedDateText(@Nullable TextView tvSelectedDate) {
        if (tvSelectedDate == null) {
            return;
        }
        String selected = toBillDateString(calendar.getTimeInMillis());
        
        Calendar today = Calendar.getInstance();
        boolean isToday = calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
        
        if (isToday) {
            SimpleDateFormat timeSdf = new SimpleDateFormat("HH:mm", Locale.CHINA);
            tvSelectedDate.setText("今天 " + timeSdf.format(calendar.getTime()));
        } else {
            tvSelectedDate.setText(selected);
        }
    }

    @Nullable
    private String toBillDateString(long millis) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
            return sdf.format(new Date(millis));
        } catch (Exception e) {
            return null;
        }
    }
}
