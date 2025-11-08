package com.example.greenfinance.presentation.bill.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.presentation.MainActivity;
import com.example.greenfinance.presentation.bill.viewmodel.ManualBillingViewModel;
import com.example.greenfinance.presentation.category.adapter.CategoryAdapter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

public class ManualBillingActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener {
    // UI组件
    private ImageView ivBack;
    private TextView tvExpense, tvIncome;
    private RecyclerView rvCategories;
    private EditText etMerchant, etRemark, etOrderNumber;
    private TextView tvDate, tvAmount;
    private Button btnNumber0, btnNumber1, btnNumber2, btnNumber3, btnNumber4,
            btnNumber5, btnNumber6, btnNumber7, btnNumber8, btnNumber9;
    private Button btnAdd, btnSubtract, btnDecimalPoint, btnRecordAgain, btnSave;
    private ImageButton btnDelete;
    private View layoutDatePicker;
    
    // 子分类展示相关
    private FrameLayout subCategoryContainer;
    private RecyclerView rvSubCategories;
    private CategoryAdapter subCategoryAdapter;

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

        // 初始化分类列表
        rvCategories = findViewById(R.id.rv_categories);
        
        // 初始化子分类容器
        subCategoryContainer = findViewById(R.id.sub_category_container);
        rvSubCategories = findViewById(R.id.rv_sub_categories);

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
    }

    private void setupListeners() {
        // 返回按钮
        ivBack.setOnClickListener(v -> finish());

        // 收支类型切换
        tvExpense.setOnClickListener(v -> viewModel.switchToExpense());
        tvIncome.setOnClickListener(v -> viewModel.switchToIncome());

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

    private void setupCategories() {
        // 设置主分类列表
        categoryAdapter = new CategoryAdapter(this);
        rvCategories.setLayoutManager(new GridLayoutManager(this, 4));
        rvCategories.setAdapter(categoryAdapter);
        
        // 设置子分类列表
        subCategoryAdapter = new CategoryAdapter(this);
        rvSubCategories.setLayoutManager(new GridLayoutManager(this, 4));
        rvSubCategories.setAdapter(subCategoryAdapter);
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
        
        // 检查是否有子分类
        if (category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
            // 有子分类，显示子分类列表
            showSubCategories(category);
        } else {
            // 没有子分类，隐藏子分类容器
            subCategoryContainer.setVisibility(View.GONE);
        }
        
        // 更新主分类选中状态
        categoryAdapter.setSelectedCategory(category);
    }

    private void showSubCategories(Category category) {
        // 创建一个只包含子分类的列表
        List<Category> subCategoryList = new ArrayList<>();
        for (Category.SubCategory subCategory : category.getSubCategories()) {
            // 为子分类创建一个虚拟的Category对象
            Category fakeCategory = new Category();
            fakeCategory.setId(subCategory.getId());
            fakeCategory.setName(subCategory.getName());
            fakeCategory.setIconIdentifier(subCategory.getIconIdentifier());
            subCategoryList.add(fakeCategory);
        }
        
        // 设置子分类数据
        subCategoryAdapter.setCategories(subCategoryList);
        
        // 显示子分类容器
        subCategoryContainer.setVisibility(View.VISIBLE);
    }

    private void handleSubCategoryClick(Category.SubCategory subCategory) {
        // 更新选中的子分类
        viewModel.setSelectedSubCategory(subCategory);
        // 创建一个虚拟的Category对象来表示子分类
        Category fakeCategory = new Category();
        fakeCategory.setId(subCategory.getId());
        fakeCategory.setName(subCategory.getName());
        fakeCategory.setIconIdentifier(subCategory.getIconIdentifier());
        subCategoryAdapter.setSelectedCategory(fakeCategory);
        
        // 注意：不隐藏子分类容器，让其保持显示状态
        // 子分类选中后框不会消失，符合用户需求
    }

    private void observeViewModel() {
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
                // 如果主分类有子分类，显示子分类列表
                if (category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
                    subCategoryContainer.setVisibility(View.VISIBLE);
                    // 创建一个只包含子分类的列表
                    List<Category> subCategoryList = new ArrayList<>();
                    for (Category.SubCategory subCategory : category.getSubCategories()) {
                        // 为子分类创建一个虚拟的Category对象
                        Category fakeCategory = new Category();
                        fakeCategory.setId(subCategory.getId());
                        fakeCategory.setName(subCategory.getName());
                        fakeCategory.setIconIdentifier(subCategory.getIconIdentifier());
                        subCategoryList.add(fakeCategory);
                    }
                    subCategoryAdapter.setCategories(subCategoryList);
                } else {
                    subCategoryContainer.setVisibility(View.GONE);
                }
            } else {
                categoryAdapter.clearSelection();
                subCategoryContainer.setVisibility(View.GONE);
            }
        });

        // 观察选中的子分类
        viewModel.getSelectedSubCategory().observe(this, subCategory -> {
            if (subCategory != null) {
                // 创建一个虚拟的Category对象来表示子分类
                Category fakeCategory = new Category();
                fakeCategory.setId(subCategory.getId());
                fakeCategory.setName(subCategory.getName());
                fakeCategory.setIconIdentifier(subCategory.getIconIdentifier());
                subCategoryAdapter.setSelectedCategory(fakeCategory);
            } else {
                subCategoryAdapter.clearSelection();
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

        // 观察保存成功状态
        viewModel.getSaveSuccess().observe(this, success -> {
            if (success != null && success) {
                // 保存成功，回到首页
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    private void updateDateDisplay(Calendar selectedDate) {
        // 获取今天的日期
        Calendar today = Calendar.getInstance();

        // 比较是否是今天
        if (selectedDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                selectedDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            tvDate.setText("今天");
        } else {
            // 显示选择的日期
            String dateStr = (selectedDate.get(Calendar.MONTH) + 1) + "月" +
                    selectedDate.get(Calendar.DAY_OF_MONTH) + "日";
            tvDate.setText(dateStr);
        }
    }

    private void showDatePicker() {
        Calendar selectedDate = viewModel.getSelectedDate().getValue();
        if (selectedDate == null) {
            selectedDate = Calendar.getInstance();
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar newDate = Calendar.getInstance();
                    newDate.set(Calendar.YEAR, year);
                    newDate.set(Calendar.MONTH, month);
                    newDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    viewModel.setSelectedDate(newDate);
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void saveBill() {
        viewModel.saveBill();
    }

    @Override
    public void finish() {
        super.finish();
    }
}