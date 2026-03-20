package com.example.greenfinance.presentation.home.view;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.presentation.home.viewmodel.BudgetManagementViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import android.widget.Button;

import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * 预算管理 Activity
 */
public class BudgetManagementActivity extends AppCompatActivity {

    private BudgetManagementViewModel viewModel;

    private MaterialToolbar toolbar;
    private EditText etBudgetAmount;
    private TextView tvCurrentBudget;
    private Button btnSave;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_management);

        viewModel = new ViewModelProvider(this).get(BudgetManagementViewModel.class);

        initViews();
        setupToolbar();
        setupListeners();
        setupObservers();
        
        // 加载当前月份的预算
        viewModel.loadCurrentMonthBudget();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etBudgetAmount = findViewById(R.id.et_budget_amount);
        tvCurrentBudget = findViewById(R.id.tv_current_budget);
        btnSave = findViewById(R.id.btn_save_budget);
    }

    private void setupToolbar() {
        if (toolbar != null) {
            toolbar.setTitle("预算管理");
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveBudget());

        // 输入监听，启用保存按钮
        etBudgetAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString().trim();
                btnSave.setEnabled(!text.isEmpty());
            }
        });
    }

    private void setupObservers() {
        // 观察当前预算
        viewModel.getCurrentBudget().observe(this, budget -> {
            if (budget != null && budget.getAmount() != null) {
                DecimalFormat df = new DecimalFormat("#,##0.00");
                tvCurrentBudget.setText("当前月度预算：¥" + df.format(budget.getAmount()));
                
                // 填充到输入框
                if (etBudgetAmount.getText() == null || etBudgetAmount.getText().toString().isEmpty()) {
                    etBudgetAmount.setText(df.format(budget.getAmount()));
                }
            } else {
                tvCurrentBudget.setText("当前月度预算：未设置");
            }
        });

        // 观察消息
        viewModel.getMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                showSnackbar(msg);
            }
        });

        // 观察保存状态
        viewModel.getSaving().observe(this, saving -> {
            if (saving != null && saving) {
                btnSave.setText("保存中…");
                btnSave.setEnabled(false);
            } else {
                btnSave.setText("保存");
                btnSave.setEnabled(true);
            }
        });
    }

    private void saveBudget() {
        String text = etBudgetAmount.getText() != null ? etBudgetAmount.getText().toString().trim() : "";
        if (text.isEmpty()) {
            showSnackbar("请输入预算金额");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(text);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showSnackbar("预算金额必须大于 0");
                return;
            }

            viewModel.saveBudget(amount);
        } catch (NumberFormatException e) {
            showSnackbar("请输入有效的金额数字");
        }
    }

    private void showSnackbar(String message) {
        View root = findViewById(android.R.id.content);
        Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
    }
}
