package com.example.greenfinance.presentation.expectedexpense.view;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.greenfinance.databinding.ActivityExpectedExpenseHistoryBinding;
import com.example.greenfinance.R;
import com.example.greenfinance.presentation.expectedexpense.viewmodel.ExpectedExpenseHistoryViewModel;
import com.example.greenfinance.presentation.expectedexpense.adapter.ExpectedExpenseAdapter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 预计支出历史界面
 */
public class ExpectedExpenseHistoryActivity extends AppCompatActivity {

    private ActivityExpectedExpenseHistoryBinding binding;
    private ExpectedExpenseHistoryViewModel viewModel;
    private ExpectedExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpectedExpenseHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ExpectedExpenseHistoryViewModel.class);

        initToolbar();
        initRecyclerView();
        initSwipeRefresh();
        setupMonthPicker();
        setupRetry();
        observeViewModel();
    }

    private void setupRetry() {
        binding.btnRetry.setOnClickListener(v -> viewModel.loadHistory());
    }

    private void setupMonthPicker() {
        updateMonthButtonText();
        binding.btnMonthPicker.setOnClickListener(v -> {
            showWheelMonthPickerDialog();
        });
    }

    private void showWheelMonthPickerDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_month_picker, null);
        android.widget.NumberPicker yearPicker = view.findViewById(R.id.year_picker);
        android.widget.NumberPicker monthPicker = view.findViewById(R.id.month_picker);
        com.google.android.material.button.MaterialButton btnCancel = view.findViewById(R.id.btn_cancel);
        com.google.android.material.button.MaterialButton btnConfirm = view.findViewById(R.id.btn_confirm);

        int currentYear = viewModel.getYear();
        int currentMonth = viewModel.getMonth();

        // 配置年份滚轮：显示最近 10 年
        yearPicker.setMinValue(currentYear - 5);
        yearPicker.setMaxValue(currentYear + 5);
        yearPicker.setValue(currentYear);
        yearPicker.setWrapSelectorWheel(false);

        // 配置月份滚轮
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(currentMonth);
        monthPicker.setWrapSelectorWheel(true);

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            viewModel.setYearMonth(yearPicker.getValue(), monthPicker.getValue());
            updateMonthButtonText();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void updateMonthButtonText() {
        // 使用 yy-MM 格式显示
        int shortYear = viewModel.getYear() % 100;
        binding.btnMonthPicker.setText(String.format(java.util.Locale.CHINA, "%02d-%02d", shortYear, viewModel.getMonth()));
    }

    private void initToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initRecyclerView() {
        adapter = new ExpectedExpenseAdapter(null); // History mode
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(adapter);
    }

    private void initSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(com.example.greenfinance.R.color.primary_color);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadHistory());
    }

    private void observeViewModel() {
        viewModel.getHistory().observe(this, history -> {
            adapter.submitList(history);
            binding.swipeRefresh.setRefreshing(false);
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.swipeRefresh.setRefreshing(isLoading);
            if (isLoading) {
                binding.layoutEmpty.setVisibility(View.GONE);
                binding.layoutError.setVisibility(View.GONE);
            }
        });

        viewModel.getIsEmpty().observe(this, isEmpty -> {
            binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                binding.layoutError.setVisibility(View.VISIBLE);
                binding.tvErrorMsg.setText(error);
                binding.layoutEmpty.setVisibility(View.GONE);
            } else {
                binding.layoutError.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
