package com.example.greenfinance.presentation.expectedexpense.view;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.databinding.ActivityExpectedExpenseAddBinding;
import com.example.greenfinance.presentation.bill.view.CategoryPickerBottomSheet;
import com.example.greenfinance.presentation.expectedexpense.viewmodel.ExpectedExpenseAddViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ExpectedExpenseAddActivity extends AppCompatActivity implements CategoryPickerBottomSheet.OnCategorySelectedListener {
    private ActivityExpectedExpenseAddBinding binding;
    private ExpectedExpenseAddViewModel viewModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpectedExpenseAddBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this, new ExpectedExpenseAddViewModel.Factory(getApplication()))
                .get(ExpectedExpenseAddViewModel.class);

        long expenseId = getIntent().getLongExtra("expense_id", -1);
        viewModel.setExpenseId(expenseId);

        initViews();
        observeViewModel();
    }

    private void initViews() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        binding.cardCategory.setOnClickListener(v -> {
            Category selectedCat = viewModel.getSelectedCategory().getValue();
            Category.SubCategory selectedSub = viewModel.getSelectedSubCategory().getValue();
            CategoryPickerBottomSheet sheet = CategoryPickerBottomSheet.newInstance(
                    BillType.EXPENSE, 
                    selectedCat != null ? selectedCat.getId() : null, 
                    selectedSub != null ? selectedSub.getId() : null
            );
            sheet.setOnCategorySelectedListener(this);
            sheet.show(getSupportFragmentManager(), "category_picker");
        });

        binding.cardDueDate.setOnClickListener(v -> {
            Calendar current = viewModel.getDueDate().getValue();
            if (current == null) current = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                Calendar cal = Calendar.getInstance();
                cal.set(year, month, dayOfMonth);
                viewModel.setDueDate(cal);
            }, current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH)).show();
        });

        binding.btnSave.setOnClickListener(v -> {
            viewModel.setAmount(binding.etAmount.getText().toString());
            viewModel.setRemark(binding.etRemark.getText().toString());
            viewModel.save();
        });
    }

    private void observeViewModel() {
        viewModel.getSelectedCategory().observe(this, category -> {
            if (category != null) {
                binding.tvCategoryName.setText(category.getName());
                IconUtils.loadIcon(this, binding.ivCategoryIcon, category.getCategoryIcon());
            }
        });

        viewModel.getSelectedSubCategory().observe(this, subCategory -> {
            if (subCategory != null) {
                binding.tvCategoryName.setText(subCategory.getName());
                IconUtils.loadIcon(this, binding.ivCategoryIcon, subCategory.getCategoryIcon());
            }
        });

        viewModel.getDueDate().observe(this, cal -> {
            if (cal != null) {
                binding.tvDueDate.setText(dateFormat.format(cal.getTime()));
            }
        });

        viewModel.getAmountDisplay().observe(this, amount -> {
            if (!binding.etAmount.getText().toString().equals(amount)) {
                binding.etAmount.setText(amount);
            }
        });

        viewModel.getRemark().observe(this, remark -> {
            if (!binding.etRemark.getText().toString().equals(remark)) {
                binding.etRemark.setText(remark);
            }
        });

        viewModel.getIsSaveSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onCategorySelected(Category mainCategory, Category.SubCategory subCategory) {
        viewModel.setSelectedCategory(mainCategory);
        if (subCategory != null) {
            viewModel.setSelectedSubCategory(subCategory);
        }
    }
}
