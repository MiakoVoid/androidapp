package com.example.greenfinance.presentation.bill.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.example.greenfinance.common.util.IconUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.presentation.bill.view.CategoryPickerBottomSheet;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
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
            toolbar.setNavigationOnClickListener(v -> finish());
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
        bill.setType(1);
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
        if (currentBill.getType() != 1 && currentBill.getType() != 2) {
            currentBill.setType(1);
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
            btnCancel.setOnClickListener(v -> finish());
        }
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> submit());
        }
    }

    private void renderBill() {
        if (bills.isEmpty()) return;
        Bill currentBill = bills.get(currentIndex);
        
        if (tvTitle != null) {
            tvTitle.setText(String.format(Locale.getDefault(), "确认账单 (%d/%d)", currentIndex + 1, bills.size()));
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
        DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            TimePickerDialog tp = new TimePickerDialog(this, (v, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);
                if (!bills.isEmpty()) {
                    bills.get(currentIndex).setBillTime(calendar.getTime());
                }
                if (tvTime != null) {
                    tvTime.setText(dateTimeFormat.format(calendar.getTime()));
                }
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            tp.show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }

    private void showCategoryPicker() {
        if (bills.isEmpty()) return;
        Bill currentBill = bills.get(currentIndex);
        CategoryPickerBottomSheet sheet = CategoryPickerBottomSheet.newInstance(
                currentBill.getType(),
                currentBill.getCategoryId() != null ? currentBill.getCategoryId() : null,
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
        int[] successCount = {0};
        int total = bills.size();
        
        for (Bill b : bills) {
            billRepository.saveBill(b).observe(this, response -> {
                if (response != null && response.isSuccess()) {
                    successCount[0]++;
                }
                
                // 检查是否全部处理完毕
                if (successCount[0] > 0 && (successCount[0] == total || b == bills.get(total - 1))) {
                    DataRefreshBus.notifyChanged();
                    Toast.makeText(this, "保存成功，共计 " + successCount[0] + " 笔账单", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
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
