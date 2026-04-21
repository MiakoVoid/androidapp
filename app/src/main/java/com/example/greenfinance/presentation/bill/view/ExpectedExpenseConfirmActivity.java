package com.example.greenfinance.presentation.bill.view;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.ExpectedExpenseRepositoryImpl;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ExpectedExpenseConfirmActivity extends AppCompatActivity {

    public static final String EXTRA_EXPECTED_EXPENSE_JSON = "extra_expected_expense_json";

    private final Gson gson = ApiClient.getGson();
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    private ExpectedExpenseRepositoryImpl expectedExpenseRepository;
    private List<ExpectedExpense> expenses = new ArrayList<>();
    private int currentIndex = 0;

    private TextView tvTitle;
    private TextView tvDueDate;
    private TextView tvCategoryName;
    private LinearLayout layoutCategoryPicker;
    private LinearLayout layoutTimePicker;
    private EditText etAmount;
    private EditText etMerchant;
    private EditText etRemark;
    private MaterialButton btnConfirm;
    private MaterialButton btnCancel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expected_expense_confirm);

        expectedExpenseRepository = ExpectedExpenseRepositoryImpl.getInstance(this);

        bindViews();
        loadExpensesFromIntent();
        setupListeners();
        renderExpense();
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
            
            int maxWidth = (int) (width * 0.9);
            if (maxWidth > dpToPx()) {
                maxWidth = dpToPx();
            }
            params.width = maxWidth;
            params.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
            params.gravity = android.view.Gravity.CENTER;
        }
    }
    
    private int dpToPx() {
        return (int) (500 * getResources().getDisplayMetrics().density);
    }

    private void bindViews() {
        tvTitle = findViewById(R.id.tv_title);
        tvDueDate = findViewById(R.id.tv_due_date);
        tvCategoryName = findViewById(R.id.tv_category_name);
        layoutCategoryPicker = findViewById(R.id.layout_category_picker);
        layoutTimePicker = findViewById(R.id.layout_time_picker);
        etAmount = findViewById(R.id.et_amount);
        etMerchant = findViewById(R.id.et_merchant);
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

    private void loadExpensesFromIntent() {
        String json = getIntent() != null ? getIntent().getStringExtra(EXTRA_EXPECTED_EXPENSE_JSON) : null;
        if (TextUtils.isEmpty(json)) {
            finish();
            return;
        }

        try {
            Type listType = new TypeToken<ArrayList<ExpectedExpense>>(){}.getType();
            expenses = gson.fromJson(json, listType);
        } catch (Exception e) {
            expenses = new ArrayList<>();
        }

        if (expenses == null || expenses.isEmpty()) {
            finish();
        }
    }

    private void setupListeners() {
        layoutCategoryPicker.setOnClickListener(v -> showCategoryPicker());
        layoutTimePicker.setOnClickListener(v -> showDateTimePicker());
        btnConfirm.setOnClickListener(v -> saveCurrentExpense());
        btnCancel.setOnClickListener(v -> nextOrFinish());
    }

    private void renderExpense() {
        if (currentIndex >= expenses.size()) {
            finish();
            return;
        }

        ExpectedExpense expense = expenses.get(currentIndex);
        String typeStr = expense.getType() == 2 ? "收入" : "支出";
        tvTitle.setText(String.format(Locale.getDefault(), "核对预计%s (%d/%d)", typeStr, currentIndex + 1, expenses.size()));
        
        if (expense.getDueDate() != null) {
            calendar.setTime(expense.getDueDate());
        }
        tvDueDate.setText(dateTimeFormat.format(calendar.getTime()));
        
        tvCategoryName.setText(TextUtils.isEmpty(expense.getCategoryName()) ? "其他" : expense.getCategoryName());
        etAmount.setText(expense.getAmount() != null ? expense.getAmount().toPlainString() : "");
        etMerchant.setText(expense.getMerchant() != null ? expense.getMerchant() : "");
        etRemark.setText(expense.getRemark() != null ? expense.getRemark() : "");
        
        btnConfirm.setText("确认");
    }

    private void showCategoryPicker() {
        ExpectedExpense current = expenses.get(currentIndex);
        CategoryPickerBottomSheet sheet = CategoryPickerBottomSheet.newInstance(
                BillType.fromInt(current.getType() > 0 ? current.getType() : 1), // 使用实体的类型
                current.getCategoryId() > 0 ? current.getCategoryId() : null,
                current.getSubCategoryId()
        );
        sheet.setOnCategorySelectedListener((mainCategory, subCategory) -> {
            current.setCategoryId(mainCategory.getId());
            current.setCategoryName(mainCategory.getName());
            current.setCategoryIcon(mainCategory.getCategoryIcon());
            if (subCategory != null) {
                current.setSubCategoryId(subCategory.getId());
                current.setCategoryName(subCategory.getName());
                current.setCategoryIcon(subCategory.getCategoryIcon());
            } else {
                current.setSubCategoryId(null);
            }
            tvCategoryName.setText(current.getCategoryName());
        });
        sheet.show(getSupportFragmentManager(), "category_picker");
    }

    private void showDateTimePicker() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_datetime_picker, null);
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.GreenFinanceDialog)
                .setView(view)
                .create();

        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        DatePicker datePicker = view.findViewById(R.id.date_picker);
        TimePicker timePicker = view.findViewById(R.id.time_picker);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnConfirm = view.findViewById(R.id.btn_confirm);

        datePicker.init(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH), null);
        timePicker.setIs24HourView(true);
        timePicker.setHour(calendar.get(Calendar.HOUR_OF_DAY));
        timePicker.setMinute(calendar.get(Calendar.MINUTE));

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
            tvDueDate.setText(dateTimeFormat.format(calendar.getTime()));
            expenses.get(currentIndex).setDueDate(calendar.getTime());
            dialog.dismiss();
        });

        dialog.show();
    }

    private void saveCurrentExpense() {
        String amountStr = etAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show();
            return;
        }

        ExpectedExpense current = expenses.get(currentIndex);
        if (current.getCategoryId() <= 0) {
            Toast.makeText(this, "请选择分类", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            current.setAmount(new BigDecimal(amountStr));
            current.setMerchant(etMerchant.getText().toString().trim());
            current.setRemark(etRemark.getText().toString().trim());
            current.setDueDate(calendar.getTime());

            expectedExpenseRepository.createExpectedExpense(current).observe(this, response -> {
                if (response != null && response.isSuccess()) {
                    DataRefreshBus.notifyChanged();
                    nextOrFinish();
                } else {
                    String errorMsg = (response != null && response.getMessage() != null) ? response.getMessage() : "未知错误";
                    // 如果错误消息已经包含了“保存失败”，则直接显示，否则添加前缀
                    if (!errorMsg.contains("保存失败")) {
                        errorMsg = "保存失败: " + errorMsg;
                    }
                    Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(this, "金额格式不正确", Toast.LENGTH_SHORT).show();
        }
    }

    private void nextOrFinish() {
        currentIndex++;
        if (currentIndex < expenses.size()) {
            renderExpense();
        } else {
            Toast.makeText(this, "核对完成", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }
}
