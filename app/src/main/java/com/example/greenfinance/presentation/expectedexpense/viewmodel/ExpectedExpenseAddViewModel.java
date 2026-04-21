package com.example.greenfinance.presentation.expectedexpense.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.ExpectedExpenseRepositoryImpl;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;

public class ExpectedExpenseAddViewModel extends AndroidViewModel {
    private final ExpectedExpenseRepositoryImpl repository;
    private final CategoryRepositoryImpl categoryRepository;

    private final MutableLiveData<Category> selectedCategory = new MutableLiveData<>();
    private final MutableLiveData<Category.SubCategory> selectedSubCategory = new MutableLiveData<>();
    private final MutableLiveData<Calendar> dueDate = new MutableLiveData<>(Calendar.getInstance());
    private final MutableLiveData<String> amountDisplay = new MutableLiveData<>("");
    private final MutableLiveData<String> remark = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isSaveSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<ExpectedExpense> expenseDetail = new MutableLiveData<>();

    private long expenseId = -1;

    public ExpectedExpenseAddViewModel(@NonNull Application application) {
        super(application);
        repository = ExpectedExpenseRepositoryImpl.getInstance(application);
        categoryRepository = CategoryRepositoryImpl.getInstance(application);
        loadCategories();
    }

    private void loadCategories() {
        categoryRepository.getCategories(1).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                categories.setValue(response.getData());
            }
        });
    }

    public void setExpenseId(long id) {
        this.expenseId = id;
        if (id != -1) {
            loadExpenseDetail(id);
        }
    }

    private void loadExpenseDetail(long id) {
        repository.getExpectedExpenseDetail(id).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                ExpectedExpense expense = response.getData();
                expenseDetail.setValue(expense);
                amountDisplay.setValue(expense.getAmount().toPlainString());
                remark.setValue(expense.getRemark());
                Calendar cal = Calendar.getInstance();
                cal.setTime(expense.getDueDate());
                dueDate.setValue(cal);
                
                // Set categories based on ID
                if (categories.getValue() != null) {
                    findAndSetCategories(expense.getCategoryId(), expense.getSubCategoryId());
                } else {
                    categories.observeForever(cats -> {
                        if (cats != null) findAndSetCategories(expense.getCategoryId(), expense.getSubCategoryId());
                    });
                }
            }
        });
    }

    private void findAndSetCategories(long catId, @Nullable Long subId) {
        List<Category> cats = categories.getValue();
        if (cats == null) return;
        for (Category c : cats) {
            if (c.getId() == catId) {
                selectedCategory.setValue(c);
                if (subId != null && c.getSubCategories() != null) {
                    for (Category.SubCategory s : c.getSubCategories()) {
                        if (s.getId() == subId) {
                            selectedSubCategory.setValue(s);
                            break;
                        }
                    }
                }
                break;
            }
        }
    }

    public void setSelectedCategory(Category category) {
        selectedCategory.setValue(category);
        selectedSubCategory.setValue(null);
    }

    public void setSelectedSubCategory(Category.SubCategory subCategory) {
        selectedSubCategory.setValue(subCategory);
    }

    public void setDueDate(Calendar cal) { dueDate.setValue(cal); }
    public void setAmount(String amount) { amountDisplay.setValue(amount); }
    public void setRemark(String text) { remark.setValue(text); }

    public void save() {
        if (selectedCategory.getValue() == null) {
            errorMessage.setValue("请选择分类");
            return;
        }
        if (amountDisplay.getValue() == null || amountDisplay.getValue().isEmpty()) {
            errorMessage.setValue("请输入金额");
            return;
        }

        ExpectedExpense expense = expenseId != -1 ? expenseDetail.getValue() : new ExpectedExpense();
        if (expense == null) expense = new ExpectedExpense();
        
        expense.setAmount(new BigDecimal(amountDisplay.getValue()));
        expense.setCategoryId(selectedCategory.getValue().getId());
        expense.setCategoryName(selectedCategory.getValue().getName());
        expense.setCategoryIcon(selectedCategory.getValue().getCategoryIcon());
        if (selectedSubCategory.getValue() != null) {
            expense.setSubCategoryId(selectedSubCategory.getValue().getId());
            expense.setCategoryName(selectedSubCategory.getValue().getName());
            expense.setCategoryIcon(selectedSubCategory.getValue().getCategoryIcon());
        } else {
            expense.setSubCategoryId(null);
        }
        expense.setDueDate(dueDate.getValue().getTime());
        expense.setRemark(remark.getValue());
        expense.setStatus(1); // 待支付

        if (expenseId != -1) {
            repository.updateExpectedExpense(expenseId, expense).observeForever(this::handleSaveResponse);
        } else {
            repository.createExpectedExpense(expense).observeForever(this::handleSaveResponse);
        }
    }

    private void handleSaveResponse(BaseResponse<ExpectedExpense> response) {
        if (response != null && response.isSuccess()) {
            isSaveSuccess.setValue(true);
        } else {
            errorMessage.setValue(response != null ? response.getMessage() : "保存失败");
        }
    }

    public LiveData<Category> getSelectedCategory() { return selectedCategory; }
    public LiveData<Category.SubCategory> getSelectedSubCategory() { return selectedSubCategory; }
    public LiveData<Calendar> getDueDate() { return dueDate; }
    public LiveData<String> getAmountDisplay() { return amountDisplay; }
    public LiveData<String> getRemark() { return remark; }
    public LiveData<Boolean> getIsSaveSuccess() { return isSaveSuccess; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<List<Category>> getCategories() { return categories; }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application application;
        public Factory(Application application) { this.application = application; }
        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(ExpectedExpenseAddViewModel.class)) {
                return (T) new ExpectedExpenseAddViewModel(application);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
