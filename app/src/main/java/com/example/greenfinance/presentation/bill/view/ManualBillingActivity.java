package com.example.greenfinance.presentation.bill.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.BillRepository;
import com.example.greenfinance.presentation.bill.viewmodel.ManualBillingViewModel;
import com.example.greenfinance.presentation.category.CategoryManagementActivity;
import com.example.greenfinance.presentation.category.adapter.CategoryAdapter;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

public class ManualBillingActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener {
    // UI组件
    private ImageView ivBack;
    private TextView tvExpense, tvIncome;
    private ImageView btnEditCategory;
    private RecyclerView rvCategories;
    private EditText etMerchant, etRemark, etOrderNumber;
    private TextView tvDate, tvAmount;
    private Button btnNumber0, btnNumber1, btnNumber2, btnNumber3, btnNumber4,
            btnNumber5, btnNumber6, btnNumber7, btnNumber8, btnNumber9;
    private Button btnAdd, btnSubtract, btnDecimalPoint, btnRecordAgain, btnSave;
    private ImageButton btnDelete;
    private View layoutDatePicker;
    
    // ViewModel
    private ManualBillingViewModel viewModel;

    // 业务变量
    private CategoryAdapter categoryAdapter;
    
    // 当前选中的主分类
    private Category selectedMainCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bill);

        initViewModel();
        initViews();
        setupListeners();
        setupCategories();
        observeViewModel();
        
        // 检查是否有预填充数据
        if (getIntent().hasExtra("bill_data")) {
            String billJson = getIntent().getStringExtra("bill_data");
            Bill bill = ApiClient.getGson().fromJson(billJson, Bill.class);
            if (bill != null) {
                viewModel.populateFromBill(bill);
            }
        } else if (getIntent().hasExtra("selected_date_millis")) {
            long selectedDateMillis = getIntent().getLongExtra("selected_date_millis", -1L);
            if (selectedDateMillis > 0) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(selectedDateMillis);
                viewModel.setSelectedDate(calendar);
            }
        }
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this, new ManualBillingViewModel.Factory(getApplication()))
                .get(ManualBillingViewModel.class);
    }

    private void initViews() {
        // 初始化顶部导航组件
        ivBack = findViewById(R.id.iv_back);
        tvExpense = findViewById(R.id.tv_expense);
        tvIncome = findViewById(R.id.tv_income);
        btnEditCategory = findViewById(R.id.btn_edit_category);

        // 初始化分类列表
        rvCategories = findViewById(R.id.rv_categories);
        
        // 初始化商户和备注输入框
        etMerchant = findViewById(R.id.et_merchant);
        etRemark = findViewById(R.id.et_remark);
        etOrderNumber = findViewById(R.id.et_order_number);

        // 初始化日期和金额显示
        tvDate = findViewById(R.id.tv_date);
        tvAmount = findViewById(R.id.tv_amount);

        // 初始化数字键盘
        btnNumber0 = findViewById(R.id.btn_number_0);
        btnNumber1 = findViewById(R.id.btn_number_1);
        btnNumber2 = findViewById(R.id.btn_number_2);
        btnNumber3 = findViewById(R.id.btn_number_3);
        btnNumber4 = findViewById(R.id.btn_number_4);
        btnNumber5 = findViewById(R.id.btn_number_5);
        btnNumber6 = findViewById(R.id.btn_number_6);
        btnNumber7 = findViewById(R.id.btn_number_7);
        btnNumber8 = findViewById(R.id.btn_number_8);
        btnNumber9 = findViewById(R.id.btn_number_9);
        btnAdd = findViewById(R.id.btn_add);
        btnSubtract = findViewById(R.id.btn_subtract);
        btnDecimalPoint = findViewById(R.id.btn_decimal_point);
        btnRecordAgain = findViewById(R.id.btn_record_again);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);

        // 初始化日期选择布局
        layoutDatePicker = findViewById(R.id.layout_date_picker);
        
        // 默认选中支出
        updateTabSelection(true);
    }

    private void setupListeners() {
        // 返回按钮
        ivBack.setOnClickListener(v -> finish());

        // 收支类型切换
        tvExpense.setOnClickListener(v -> {
            viewModel.switchToExpense();
            if (categoryAdapter != null) categoryAdapter.collapseAll();
            updateTabSelection(true);
        });
        tvIncome.setOnClickListener(v -> {
            viewModel.switchToIncome();
            if (categoryAdapter != null) categoryAdapter.collapseAll();
            updateTabSelection(false);
        });
        
        // 编辑分类按钮
        btnEditCategory.setOnClickListener(v -> {
            startActivity(new Intent(this, CategoryManagementActivity.class));
        });

        // 数字按钮
        btnNumber0.setOnClickListener(v -> viewModel.appendNumber("0"));
        btnNumber1.setOnClickListener(v -> viewModel.appendNumber("1"));
        btnNumber2.setOnClickListener(v -> viewModel.appendNumber("2"));
        btnNumber3.setOnClickListener(v -> viewModel.appendNumber("3"));
        btnNumber4.setOnClickListener(v -> viewModel.appendNumber("4"));
        btnNumber5.setOnClickListener(v -> viewModel.appendNumber("5"));
        btnNumber6.setOnClickListener(v -> viewModel.appendNumber("6"));
        btnNumber7.setOnClickListener(v -> viewModel.appendNumber("7"));
        btnNumber8.setOnClickListener(v -> viewModel.appendNumber("8"));
        btnNumber9.setOnClickListener(v -> viewModel.appendNumber("9"));

        // 小数点按钮
        btnDecimalPoint.setOnClickListener(v -> viewModel.appendDecimalPoint());

        // 删除按钮
        btnDelete.setOnClickListener(v -> viewModel.deleteLastCharacter());

        // 再记一笔按钮
        btnRecordAgain.setOnClickListener(v -> viewModel.resetForm());

        // 保存按钮
        btnSave.setOnClickListener(v -> {
            String buttonText = btnSave.getText().toString();
            if (buttonText.equals("=")) {
                // 点击等号，计算表达式结果
                viewModel.showCalculationResult();
            } else {
                // 点击保存，创建账单
                saveBill();
            }
        });


        // 日期选择
        layoutDatePicker.setOnClickListener(v -> showDatePicker());

        // 加减按钮处理
        btnAdd.setOnClickListener(v -> viewModel.appendOperator("+"));
        btnSubtract.setOnClickListener(v -> viewModel.appendOperator("-"));

        // 文本输入监听
        etMerchant.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                viewModel.setMerchant(s.toString());
            }
        });

        etRemark.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                viewModel.setRemark(s.toString());
            }
        });

        etOrderNumber.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                viewModel.setOrderNumber(s.toString());
            }
        });
    }

    private void updateTabSelection(boolean isExpense) {
        tvExpense.setSelected(isExpense);
        tvIncome.setSelected(!isExpense);
        
        // 动态更新文本颜色，增强选中视觉效果
        tvExpense.setTextColor(getResources().getColor(isExpense ? R.color.expense_color : R.color.text_secondary, getTheme()));
        tvIncome.setTextColor(getResources().getColor(!isExpense ? R.color.income_color : R.color.text_secondary, getTheme()));
    }

    private void setupCategories() {
        categoryAdapter = new CategoryAdapter(this);
        int spanCount = calculateSpanCount();
        categoryAdapter.setSpanCount(spanCount);
        rvCategories.setLayoutManager(new GridLayoutManager(this, spanCount));
        rvCategories.setAdapter(categoryAdapter);

        // 200ms ease-out animation for smooth displacement
        androidx.recyclerview.widget.DefaultItemAnimator animator = new androidx.recyclerview.widget.DefaultItemAnimator();
        animator.setAddDuration(200);
        animator.setRemoveDuration(200);
        animator.setMoveDuration(200);
        animator.setChangeDuration(200);
        rvCategories.setItemAnimator(animator);
    }

    private int calculateSpanCount() {
        // Calculate based on screen width
        // Icon (48) + padding/spacing. Roughly 72dp per column is a good target.
        int widthDp = getResources().getConfiguration().screenWidthDp;
        int spanCount = Math.max(4, widthDp / 72);
        return spanCount;
    }

    @Override
    public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Recalculate columns on rotation/split screen
        int newSpanCount = calculateSpanCount();
        if (rvCategories.getLayoutManager() instanceof GridLayoutManager) {
            GridLayoutManager lm = (GridLayoutManager) rvCategories.getLayoutManager();
            lm.setSpanCount(newSpanCount);
            categoryAdapter.setSpanCount(newSpanCount);
            // Request layout to update immediately
            rvCategories.requestLayout();
        }
    }

    @Override
    public void onMainCategoryClick(Category category) {
        handleMainCategoryClick(category);
    }

    @Override
    public void onSubCategoryClick(Category.SubCategory subCategory) {
        handleSubCategoryClick(subCategory);
    }

    private void handleMainCategoryClick(Category category) {
        // 更新选中的主分类
        selectedMainCategory = category;
        viewModel.setSelectedCategory(category);
        
        // 展开/收起子分类 (手风琴效果)
        categoryAdapter.toggleCategoryExpansion(category);
        
        // 更新主分类选中状态
        categoryAdapter.setSelectedCategory(category);
    }

    private void handleSubCategoryClick(Category.SubCategory subCategory) {
        // 更新选中的子分类
        viewModel.setSelectedSubCategory(subCategory);
        categoryAdapter.setSelectedSubCategory(subCategory);
    }

    private void observeViewModel() {
        // 观察收支类型变化
        viewModel.getBillType().observe(this, type -> {
            boolean isExpense = type == BillType.EXPENSE;
            updateTabSelection(isExpense);
        });

        // 观察分类数据
        viewModel.getCategories().observe(this, categories -> {
            if (categories != null) {
                categoryAdapter.setCategories(categories);
            } else {
                categoryAdapter.setCategories(new ArrayList<>());
            }
        });

        // 观察金额显示和按钮文本
        viewModel.getAmountDisplay().observe(this, amount -> {
            if (amount != null) {
                // 显示金额
                tvAmount.setText(amount.isEmpty() ? "0.00" : amount);
                
                // 根据金额内容动态更新按钮文本
                btnSave.setText(
                    (amount.contains("+") || amount.contains("-")) ? "=" : "保存"
                );
            }
        });

        // 观察选中的分类
        viewModel.getSelectedCategory().observe(this, category -> {
            if (category != null) {
                categoryAdapter.setSelectedCategory(category);
                // Expand if selected programmatically
                // categoryAdapter.toggleCategoryExpansion(category); // Optional: might conflict with user interaction
            } else {
                categoryAdapter.clearSelection();
                categoryAdapter.collapseAll();
            }
        });

        // 观察选中的子分类
        viewModel.getSelectedSubCategory().observe(this, subCategory -> {
            if (subCategory != null) {
                categoryAdapter.setSelectedSubCategory(subCategory);
            } else {
                categoryAdapter.clearSelection(); // Should ideally just clear subcategory selection
            }
        });

        // 观察其他数据
        viewModel.getSelectedDate().observe(this, calendar -> {
            if (calendar != null) {
                updateDateDisplay(calendar);
            }
        });

        viewModel.getMerchant().observe(this, merchant -> {
            if (!Objects.equals(etMerchant.getText().toString(), merchant)) {
                etMerchant.setText(merchant);
            }
        });

        viewModel.getRemark().observe(this, remark -> {
            if (!Objects.equals(etRemark.getText().toString(), remark)) {
                etRemark.setText(remark);
            }
        });

        viewModel.getOrderNumber().observe(this, orderNumber -> {
            if (!Objects.equals(etOrderNumber.getText().toString(), orderNumber)) {
                etOrderNumber.setText(orderNumber);
            }
        });

        // 观察错误信息
        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        // 观察保存状态
        viewModel.getSaveSuccess().observe(this, success -> {
            if (success != null && success) {
                android.widget.Toast.makeText(this, "保存成功", android.widget.Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        });
    }

    private void updateDateDisplay(Calendar selectedDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM月dd日", Locale.CHINA);
        tvDate.setText(sdf.format(selectedDate.getTime()));
    }


    private void showDatePicker() {
        Calendar selectedDate = viewModel.getSelectedDate().getValue();
        if (selectedDate == null) {
            selectedDate = Calendar.getInstance();
        }

        Calendar finalSelectedDate = selectedDate;
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    // Date selected, now show TimePicker
                    showTimePicker(year, month, dayOfMonth, finalSelectedDate);
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker(int year, int month, int dayOfMonth, Calendar originalDate) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    Calendar newDate = Calendar.getInstance();
                    newDate.set(Calendar.YEAR, year);
                    newDate.set(Calendar.MONTH, month);
                    newDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    newDate.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    newDate.set(Calendar.MINUTE, minute);
                    // Add seconds from original date or default to 00
                    newDate.set(Calendar.SECOND, originalDate.get(Calendar.SECOND));

                    viewModel.setSelectedDate(newDate);
                },
                originalDate.get(Calendar.HOUR_OF_DAY),
                originalDate.get(Calendar.MINUTE),
                true // 24 hour format
        );
        timePickerDialog.show();
    }

    private void saveBill() {
        viewModel.saveBill();
    }

    @Override
    public void finish() {
        super.finish();
    }
}
