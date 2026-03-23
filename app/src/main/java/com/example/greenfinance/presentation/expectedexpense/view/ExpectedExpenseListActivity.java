package com.example.greenfinance.presentation.expectedexpense.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Budget;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.databinding.ActivityExpectedExpenseListBinding;
import com.example.greenfinance.presentation.expectedexpense.adapter.ExpectedExpenseAdapter;
import com.example.greenfinance.presentation.expectedexpense.viewmodel.ExpectedExpenseListViewModel;

public class ExpectedExpenseListActivity extends AppCompatActivity implements ExpectedExpenseAdapter.OnItemClickListener {
    private ActivityExpectedExpenseListBinding binding;
    private ExpectedExpenseListViewModel viewModel;
    private ExpectedExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpectedExpenseListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this, new ExpectedExpenseListViewModel.Factory(getApplication()))
                .get(ExpectedExpenseListViewModel.class);

        int year = getIntent().getIntExtra("year", -1);
        int month = getIntent().getIntExtra("month", -1);
        if (year != -1 && month != -1) {
            viewModel.setMonth(year, month);
        }

        initViews();
        observeViewModel();
        viewModel.refresh();
    }

    private void initViews() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        adapter = new ExpectedExpenseAdapter(this);
        binding.rvList.setLayoutManager(new LinearLayoutManager(this));
        binding.rvList.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
        
        binding.rvList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (!recyclerView.canScrollVertically(1)) {
                    viewModel.loadMore();
                }
            }
        });

        binding.fabAddExpectedExpense.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExpectedExpenseAddActivity.class);
            startActivity(intent);
        });

        binding.cardBudget.setOnClickListener(v -> showEditBudgetDialog());
    }

    private void showEditBudgetDialog() {
        Budget current = viewModel.getBudget().getValue();
        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (current != null) {
            editText.setText(String.valueOf(current.getAmount()));
        }
        editText.setHint("输入预算金额");

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("设置本月预算")
                .setView(editText)
                .setPositiveButton("保存", (dialog, which) -> {
                    String input = editText.getText().toString().trim();
                    if (input.isEmpty()) {
                        Toast.makeText(this, "金额不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double amount = Double.parseDouble(input);
                        if (amount < 0) {
                            Toast.makeText(this, "金额不能为负数", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        viewModel.updateBudget(amount);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "请输入有效的金额", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void observeViewModel() {
        viewModel.getExpenses().observe(this, expenses -> {
            adapter.submitList(expenses);
            if (expenses == null || expenses.isEmpty()) {
                binding.layoutState.setVisibility(View.VISIBLE);
                binding.tvStateTitle.setText("暂无记录");
                binding.tvStateMessage.setText("该时间段内暂无记录");
                binding.ivEmpty.setImageResource(R.drawable.ic_empty_state);
            } else {
                binding.layoutState.setVisibility(View.GONE);
            }
        });

        viewModel.getIsLoading().observe(this, loading -> binding.swipeRefresh.setRefreshing(loading));

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                if (adapter.getItemCount() == 0) {
                    binding.layoutState.setVisibility(View.VISIBLE);
                    binding.tvStateTitle.setText("加载出错");
                    binding.tvStateMessage.setText(message);
                    binding.ivEmpty.setImageResource(R.drawable.ic_help);
                }
            }
        });

        viewModel.getBudget().observe(this, budget -> {
            if (budget != null) {
                binding.tvBudgetValue.setText(String.format("¥%.2f", budget.getAmount()));
            } else {
                binding.tvBudgetValue.setText("—");
            }
        });
    }

    @Override
    public void onItemClick(ExpectedExpense item) {
        if (item.isPaid()) {
            Toast.makeText(this, "已支付项目无法编辑", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ExpectedExpenseAddActivity.class);
        intent.putExtra("expense_id", item.getId());
        startActivity(intent);
    }

    @Override
    public void onConfirmClick(ExpectedExpense item) {
        viewModel.confirmExpense(item.getId());
    }

    @Override
    public void onDeleteClick(ExpectedExpense item) {
        viewModel.deleteExpense(item.getId());
    }
}
