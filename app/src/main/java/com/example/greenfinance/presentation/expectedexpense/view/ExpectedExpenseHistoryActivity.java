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
import com.example.greenfinance.presentation.expectedexpense.adapter.ExpectedExpenseAdapter;
import com.example.greenfinance.presentation.expectedexpense.viewmodel.ExpectedExpenseHistoryViewModel;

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
        binding.btnMonth_picker.setOnClickListener(v -> {
            showMonthPickerDialog();
        });
    }

    private void showMonthPickerDialog() {
        // 使用项目中已有的日期选择器或简单的自定义选择器
        // 鉴于 MaterialDatePicker 不直接支持月视图，这里使用简单的系统选择器或自定义对话框
        android.app.DatePickerDialog dpd = new android.app.DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            viewModel.setYearMonth(year, month + 1);
            updateMonthButtonText();
        }, viewModel.getYear(), viewModel.getMonth() - 1, 1);
        
        // 尝试只显示年和月（部分 Android 版本生效）
        try {
            java.lang.reflect.Field[] fields = dpd.getClass().getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                if (field.getName().equals("mDatePicker")) {
                    field.setAccessible(true);
                    android.widget.DatePicker datePicker = (android.widget.DatePicker) field.get(dpd);
                    if (datePicker != null) {
                        // 隐藏日
                        int daySpinnerId = android.content.res.Resources.getSystem().getIdentifier("day", "id", "android");
                        if (daySpinnerId != 0) {
                            View daySpinner = datePicker.findViewById(daySpinnerId);
                            if (daySpinner != null) daySpinner.setVisibility(View.GONE);
                        }
                    }
                }
            }
        } catch (Exception ignored) {}

        dpd.setTitle("选择查询月份");
        dpd.show();
    }

    private void updateMonthButtonText() {
        binding.btnMonth_picker.setText(String.format(java.util.Locale.CHINA, "%d年%02d月", viewModel.getYear(), viewModel.getMonth()));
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
