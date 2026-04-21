package com.example.greenfinance.presentation.bill.view;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.TextView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import com.example.greenfinance.common.util.IconUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.presentation.bill.view.CategoryPickerBottomSheet;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class OcrResultConfirmActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_JSON = "extra_bill_json";

    private final Gson gson = ApiClient.getGson();
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    private BillRepositoryImpl billRepository;
    private List<Bill> bills = new ArrayList<>();
    private int currentIndex = 0;

    private TextView tvTitle;
    private TextView tvTime;
    private TextView tvCategoryName;
    private LinearLayout layoutCategoryPicker;
    private LinearLayout layoutTimePicker;
    private EditText etAmount;
    private EditText etMerchant;
    private EditText etPaymentMethod;
    private EditText etOrderNumber;
    private EditText etRemark;
    private MaterialButton btnConfirm;
    private MaterialButton btnCancel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr_result_confirm);

        billRepository = BillRepositoryImpl.getInstance(this);

        bindViews();
        loadBillFromIntent();
        setupListeners();
        renderBill();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onStart() {
        super.onStart();
        if (getWindow() != null) {
            android.view.WindowManager.LayoutParams params = getWindow().getAttributes();
            
            int width;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                android.view.WindowMetrics windowMetrics = getWindowManager().getCurrentWindowMetrics();
                android.graphics.Rect bounds = windowMetrics.getBounds();
                width = bounds.width();
            } else {
                android.util.DisplayMetrics displayMetrics = new android.util.DisplayMetrics();
                getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
                width = displayMetrics.widthPixels;
            }
            
            // 适当扩大宽度，适应不同屏幕
            int maxWidth = width - dpToPx(16);
            if (maxWidth > dpToPx(600)) {
                maxWidth = dpToPx(600);
            }
            params.width = maxWidth;
            params.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
            params.gravity = android.view.Gravity.CENTER;
            getWindow().setAttributes(params);
        }
    }
    
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void bindViews() {
        tvTitle = findViewById(R.id.tv_title);
        tvTime = findViewById(R.id.tv_time);
        tvCategoryName = findViewById(R.id.tv_category_name);
        layoutCategoryPicker = findViewById(R.id.layout_category_picker);
        layoutTimePicker = findViewById(R.id.layout_time_picker);
        etAmount = findViewById(R.id.et_amount);
        etMerchant = findViewById(R.id.et_merchant);
        etPaymentMethod = findViewById(R.id.et_payment_method);
        etOrderNumber = findViewById(R.id.et_order_number);
        etRemark = findViewById(R.id.et_remark);
        btnConfirm = findViewById(R.id.btn_confirm);
        btnCancel = findViewById(R.id.btn_cancel);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> {
                hideKeyboard();
                finish();
            });
        }
    }

    private void loadBillFromIntent() {
        String json = getIntent() != null ? getIntent().getStringExtra(EXTRA_BILL_JSON) : null;
        if (TextUtils.isEmpty(json)) {
            addEmptyBill();
            return;
        }
        
        // 记录接收到的原始 JSON，方便调试
        android.util.Log.d("OcrResultConfirm", "Received JSON: " + json);

        try {
            // 尝试直接解析为 List<Bill>
            Type listType = new TypeToken<ArrayList<Bill>>(){}.getType();
            bills = gson.fromJson(json, listType);
            
            // 如果解析结果不是 List 或为空，尝试解析为单个对象
            if (bills == null || bills.isEmpty()) {
                // 如果是单个对象
                Bill singleBill = gson.fromJson(json, Bill.class);
                if (singleBill != null && (singleBill.getAmount() != null || !TextUtils.isEmpty(singleBill.getMerchant()))) {
                    bills = new ArrayList<>();
                    bills.add(singleBill);
                }
            }
        } catch (Exception e) {
            android.util.Log.e("OcrResultConfirm", "Error parsing intent JSON: " + e.getMessage());
            bills = new ArrayList<>();
        }

        if (bills == null || bills.isEmpty()) {
            addEmptyBill();
        }
        
        setupCurrentBill();
    }

    private void addEmptyBill() {
        Bill bill = new Bill();
        bill.setType(BillType.EXPENSE);
        bill.setBillTime(calendar.getTime());
        bills = new ArrayList<>();
        bills.add(bill);
    }

    private void setupCurrentBill() {
        if (currentIndex < 0 || currentIndex >= bills.size()) return;
        Bill currentBill = bills.get(currentIndex);
        if (currentBill.getBillTime() != null) {
            calendar.setTime(currentBill.getBillTime());
        } else {
            currentBill.setBillTime(calendar.getTime());
        }
        if (currentBill.getType() != BillType.EXPENSE && currentBill.getType() != BillType.INCOME) {
            currentBill.setType(BillType.EXPENSE);
        }
        if (currentBill.getAmount() == null && currentBill.getOriginalAmount() != null) {
            currentBill.setAmount(currentBill.getOriginalAmount());
        }
    }

    private void setupListeners() {
        if (layoutTimePicker != null) {
            layoutTimePicker.setOnClickListener(v -> showDateTimePicker());
        }
        if (layoutCategoryPicker != null) {
            layoutCategoryPicker.setOnClickListener(v -> showCategoryPicker());
        }
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                hideKeyboard();
                finish();
            });
        }
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> submit());
        }
    }

    private void renderBill() {
        if (bills.isEmpty() || currentIndex < 0 || currentIndex >= bills.size()) return;
        Bill currentBill = bills.get(currentIndex);

        if (tvTitle != null) {
            String typeStr = (currentBill.getType() == BillType.INCOME) ? "收入" : "支出";
            tvTitle.setText(String.format(Locale.getDefault(), "确认%s (%d/%d)", typeStr, currentIndex + 1, bills.size()));
        }
        
        if (tvTime != null) {
            tvTime.setText(dateTimeFormat.format(calendar.getTime()));
        }

        if (tvCategoryName != null) {
            String name = currentBill.getFullCategoryName();
            tvCategoryName.setText(!TextUtils.isEmpty(name) ? name : "未分类");
        }

        if (etAmount != null) {
            BigDecimal amount = currentBill.getAmount();
            etAmount.setText(amount != null ? amount.toPlainString() : "");
        }
        if (etMerchant != null) {
            etMerchant.setText(currentBill.getMerchant() != null ? currentBill.getMerchant() : "");
        }
        if (etPaymentMethod != null) {
            etPaymentMethod.setText(currentBill.getPaymentMethod() != null ? currentBill.getPaymentMethod() : "");
        }
        if (etOrderNumber != null) {
            etOrderNumber.setText(currentBill.getOrderNumber() != null ? currentBill.getOrderNumber() : "");
        }
        if (etRemark != null) {
            etRemark.setText(currentBill.getRemark() != null ? currentBill.getRemark() : "");
        }
        
        if (btnConfirm != null) {
            btnConfirm.setText(currentIndex == bills.size() - 1 ? "确认保存" : "下一步");
        }
    }

    private void showDateTimePicker() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_datetime_picker, null);
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.GreenFinanceDialog)
                .setView(view)
                .create();

        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        DatePicker datePicker = view.findViewById(R.id.date_picker);
        TimePicker timePicker = view.findViewById(R.id.time_picker);
        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel);
        MaterialButton btnConfirm = view.findViewById(R.id.btn_confirm);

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

            if (!bills.isEmpty() && currentIndex >= 0 && currentIndex < bills.size()) {
                bills.get(currentIndex).setBillTime(calendar.getTime());
            }

            if (tvTime != null) {
                tvTime.setText(dateTimeFormat.format(calendar.getTime()));
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showCategoryPicker() {
        if (bills.isEmpty() || currentIndex < 0 || currentIndex >= bills.size()) return;
        Bill currentBill = bills.get(currentIndex);
        CategoryPickerBottomSheet sheet = CategoryPickerBottomSheet.newInstance(
                currentBill.getType() != null ? currentBill.getType() : BillType.EXPENSE,
                currentBill.getCategoryId(),
                currentBill.getSubCategoryId()
        );
        sheet.setOnCategorySelectedListener((mainCategory, subCategory) -> {
            currentBill.setCategoryId(mainCategory.getId());
            currentBill.setCategoryName(mainCategory.getName());
            currentBill.setCategoryIcon(mainCategory.getCategoryIcon());
            if (subCategory != null) {
                currentBill.setSubCategoryId(subCategory.getId());
                currentBill.setSubCategoryName(subCategory.getName());
            } else {
                currentBill.setSubCategoryId(null);
                currentBill.setSubCategoryName(null);
            }
            renderBill();
        });
        sheet.show(getSupportFragmentManager(), "category_picker");
    }

    private void submit() {
        if (bills.isEmpty()) return;
        
        // 更新当前账单数据
        Bill currentBill = bills.get(currentIndex);
        BigDecimal amount = parseAmount(etAmount);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            Toast.makeText(this, "请输入正确金额", Toast.LENGTH_SHORT).show();
            return;
        }
        currentBill.setAmount(amount);
        if (currentBill.getOriginalAmount() == null) {
            currentBill.setOriginalAmount(amount);
        }
        if (currentBill.getRefundAmount() == null) {
            currentBill.setRefundAmount(BigDecimal.ZERO);
        }
        if (etMerchant != null) {
            currentBill.setMerchant(String.valueOf(etMerchant.getText()).trim());
        }
        if (etPaymentMethod != null) {
            currentBill.setPaymentMethod(String.valueOf(etPaymentMethod.getText()).trim());
        }
        if (etOrderNumber != null) {
            currentBill.setOrderNumber(String.valueOf(etOrderNumber.getText()).trim());
        }
        if (etRemark != null) {
            currentBill.setRemark(String.valueOf(etRemark.getText()).trim());
        }
        currentBill.setBillTime(calendar.getTime());

        // 如果不是最后一个，进入下一个
        if (currentIndex < bills.size() - 1) {
            currentIndex++;
            setupCurrentBill();
            renderBill();
            return;
        }

        // 最后一个，执行批量保存
        if (btnConfirm != null) {
            btnConfirm.setEnabled(false);
        }
        
        saveAllBills();
    }

    private void saveAllBills() {
        int total = bills.size();
        int[] processedCount = {0};
        int[] successCount = {0};
        int[] failCount = {0};
        
        for (Bill b : bills) {
            billRepository.saveBill(b).observe(this, response -> {
                synchronized (this) {
                    processedCount[0]++;
                    if (response != null && response.isSuccess()) {
                        successCount[0]++;
                    } else {
                        failCount[0]++;
                        android.util.Log.e("OcrResultConfirm", "Failed to save bill: " + (response != null ? response.getMessage() : "unknown"));
                    }
                    
                    // 检查是否全部处理完毕
                    if (processedCount[0] == total) {
                        if (btnConfirm != null) {
                            btnConfirm.setEnabled(true);
                        }
                        
                        DataRefreshBus.notifyChanged();
                        
                        // 根据结果展示不同提示
                        if (failCount[0] == 0) {
                            Toast.makeText(this, "保存成功，共计 " + successCount[0] + " 笔账单", Toast.LENGTH_SHORT).show();
                        } else if (successCount[0] > 0) {
                            Toast.makeText(this, "保存完成：成功 " + successCount[0] + " 笔，失败 " + failCount[0] + " 笔", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_LONG).show();
                            return; // 全部失败时不关闭页面
                        }
                        
                        hideKeyboard();
                        finish();
                    }
                }
            });
        }
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private BigDecimal parseAmount(EditText et) {
        if (et == null || et.getText() == null) {
            return null;
        }
        String s = et.getText().toString().trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }
}
