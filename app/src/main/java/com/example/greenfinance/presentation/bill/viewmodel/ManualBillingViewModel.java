package com.example.greenfinance.presentation.bill.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryRepositoryImpl;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 手动记账ViewModel
 * 负责处理记账界面的业务逻辑和数据管理
 */
public class ManualBillingViewModel extends AndroidViewModel {

    private final CategoryRepositoryImpl categoryRepository;
    private final BillRepositoryImpl billRepository;

    // 收支类型
    private final MutableLiveData<BillType> billType = new MutableLiveData<>(BillType.EXPENSE);

    // 金额相关
    private final MutableLiveData<StringBuilder> amountBuilder = new MutableLiveData<>(new StringBuilder());
    private final MutableLiveData<StringBuilder> expressionBuilder = new MutableLiveData<>(new StringBuilder());
    private final MutableLiveData<String> amountDisplay = new MutableLiveData<>("");

    // 日期
    private final MutableLiveData<Calendar> selectedDate = new MutableLiveData<>(Calendar.getInstance());

    // 分类数据
    // 使用MediatorLiveData来处理分类加载和自动选中逻辑
    public final MediatorLiveData<List<Category>> categories = new MediatorLiveData<>();

    private final MutableLiveData<Category> selectedCategory = new MutableLiveData<>();
    private final MutableLiveData<Category.SubCategory> selectedSubCategory = new MutableLiveData<>();

    // 待恢复的选中状态（用于从Bill填充数据时）
    private Long pendingCategoryId;
    private Long pendingSubCategoryId;

    // 商户、备注、订单号
    private final MutableLiveData<String> merchant = new MutableLiveData<>("");
    private final MutableLiveData<String> remark = new MutableLiveData<>("");
    private final MutableLiveData<String> orderNumber = new MutableLiveData<>("");

    // 退款金额
    private final MutableLiveData<BigDecimal> refundAmount = new MutableLiveData<>(BigDecimal.ZERO);

    // 错误信息
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // 保存触发器
    private final MutableLiveData<Bill> saveTrigger = new MutableLiveData<>();
    
    // 保存结果
    public final LiveData<Boolean> saveResult;
    
    // 计算结果显示状态
    private final MutableLiveData<Boolean> showResult = new MutableLiveData<>(false);

    public ManualBillingViewModel(@NonNull Application application) {
        super(application);
        categoryRepository = CategoryRepositoryImpl.getInstance(application);
        billRepository = BillRepositoryImpl.getInstance(application);
        
        // 配置分类加载逻辑
        LiveData<List<Category>> source = Transformations.switchMap(billType, type -> {
            return Transformations.map(categoryRepository.getCategories(type.getValue()), response -> {
                if (response != null && response.isSuccess()) {
                    return response.getData();
                }
                return null;
            });
        });
        
        categories.addSource(source, list -> {
            categories.setValue(list);
            if (list != null) {
                trySelectPendingCategory(list);
            }
        });

        // 配置保存结果逻辑
        saveResult = Transformations.switchMap(saveTrigger, bill -> {
            return Transformations.map(billRepository.saveBill(bill), response -> {
                boolean success = response != null && response.isSuccess();
                if (!success) {
                    errorMessage.setValue(response != null && response.getMessage() != null ? 
                            response.getMessage() : "保存失败，请重试");
                }
                return success;
            });
        });
    }

    // Getter方法
    public LiveData<BillType> getBillType() {
        return billType;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getAmountDisplay() {
        return amountDisplay;
    }

    public LiveData<Calendar> getSelectedDate() {
        return selectedDate;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<Category> getSelectedCategory() {
        return selectedCategory;
    }

    public LiveData<Category.SubCategory> getSelectedSubCategory() {
        return selectedSubCategory;
    }

    public LiveData<String> getMerchant() {
        return merchant;
    }

    public LiveData<String> getRemark() {
        return remark;
    }

    public LiveData<String> getOrderNumber() {
        return orderNumber;
    }

    public LiveData<BigDecimal> getRefundAmount() {
        return refundAmount;
    }

    // 保存状态的Getter方法
    public LiveData<Boolean> getSaveSuccess() {
        return saveResult;
    }
    
    // 计算结果显示状态的Getter方法
    public LiveData<Boolean> getShowResult() {
        return showResult;
    }

    // Setter方法
    public void setBillType(BillType type) {
        if (billType.getValue() != type) {
            billType.setValue(type);
            // loadCategories(); // switchMap会自动响应变化
        }
    }

    public void setSelectedDate(Calendar date) {
        selectedDate.setValue(date);
    }

    public void setSelectedCategory(Category category) {
        selectedCategory.setValue(category);
        // 清除子分类选择
        selectedSubCategory.setValue(null);
    }

    public void setSelectedSubCategory(Category.SubCategory subCategory) {
        selectedSubCategory.setValue(subCategory);
        // 查找并设置对应的主分类
        // 注意：这里categories变成了LiveData，需要使用getValue()
        if (categories.getValue() != null) {
            for (Category category : categories.getValue()) {
                if (category.getId() == subCategory.getCategoryId()) {
                    selectedCategory.setValue(category);
                    break;
                }
            }
        }
    }

    public void setMerchant(String merchant) {
        this.merchant.setValue(merchant);
    }

    public void setRemark(String remark) {
        this.remark.setValue(remark);
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber.setValue(orderNumber);
    }

    public void setRefundAmount(BigDecimal amount) {
        this.refundAmount.setValue(amount != null ? amount : BigDecimal.ZERO);
    }

    /**
     * 移除旧的loadCategories方法
     */
    /*
    private void loadCategories() {
        Boolean expense = isExpense.getValue();
        if (expense != null) {
            categoryRepository.getCategories(expense ? 1 : 2).observeForever(response -> {
                if (response != null && response.isSuccess() && response.getData() != null) {
                    categories.setValue(response.getData());
                }
            });
        }
    }
    */

    /**
     * 切换到支出类型
     */
    public void switchToExpense() {
        setBillType(BillType.EXPENSE);
    }

    /**
     * 切换到收入类型
     */
    public void switchToIncome() {
        setBillType(BillType.INCOME);
    }

    /**
     * 添加数字
     * @param number 数字字符
     */
    public void appendNumber(String number) {
        // 如果正在显示结果，输入数字应该在结果基础上继续输入，而不是重置
        Boolean isShowResult = showResult.getValue();
        if (isShowResult != null && isShowResult) {
            handleResultState(number);
            return;
        }
        
        // 处理正常输入状态
        handleNormalInput(number);
    }

    /**
     * 处理结果显示状态下的数字输入
     * @param number 输入的数字
     */
    private void handleResultState(String number) {
        // 获取当前结果作为新的起始值
        BigDecimal result = calculateExpression();
        StringBuilder current = new StringBuilder(result.toString());
        
        // 重置表达式和结果状态
        expressionBuilder.setValue(new StringBuilder());
        showResult.setValue(false);
        
        // 处理数字输入
        processNumberInput(current, number);
        
        // 更新显示
        updateAmountDisplay();
    }

    /**
     * 处理正常状态下的数字输入
     * @param number 输入的数字
     */
    private void handleNormalInput(String number) {
        StringBuilder current = amountBuilder.getValue();
        StringBuilder expression = expressionBuilder.getValue();

        if (current == null) current = new StringBuilder();
        if (expression == null) expression = new StringBuilder();

        // 处理数字输入
        processNumberInput(current, number);

        amountBuilder.setValue(current);

        // 更新显示
        updateAmountDisplay();
    }

    /**
     * 处理数字输入的通用逻辑
     * @param current 当前数字构建器
     * @param number 输入的数字
     */
    private void processNumberInput(StringBuilder current, String number) {
        // 检查是否是初始状态（空）
        if (current.length() == 0 && !number.equals(".")) {
            // 如果是初始状态且输入的不是小数点，直接添加
            current.append(number);
        } else {
            // 检查小数点后是否已经有两位数字
            int dotIndex = current.toString().indexOf(".");
            if (dotIndex != -1 && current.length() - dotIndex > 2) {
                // 已经有两位小数，不能再添加
                return;
            }

            // 添加数字
            current.append(number);
        }
    }

    /**
     * 添加小数点
     */
    public void appendDecimalPoint() {
        // 如果正在显示结果，输入小数点应该在结果基础上继续输入
        Boolean isShowResult = showResult.getValue();
        if (isShowResult != null && isShowResult) {
            handleResultState("."); // 复用处理结果显示状态的逻辑
            return;
        }
        
        StringBuilder current = amountBuilder.getValue();
        if (current == null) current = new StringBuilder();

        // 检查是否已经包含小数点
        if (!current.toString().contains(".")) {
            // 如果当前为空，先添加0
            if (current.length() == 0) {
                current.append("0");
            }
            current.append(".");
            amountBuilder.setValue(current);
            updateAmountDisplay();
        }
    }

    /**
     * 添加操作符
     * @param operator 操作符 "+" 或 "-"
     */
    public void appendOperator(String operator) {
        // 如果正在显示结果，则使用结果作为新表达式的开始
        Boolean isShowResult = showResult.getValue();
        StringBuilder expression = expressionBuilder.getValue();
        StringBuilder current = amountBuilder.getValue();

        if (expression == null) expression = new StringBuilder();
        if (current == null) current = new StringBuilder();

        if (isShowResult != null && isShowResult) {
            // 使用当前结果作为新表达式的开始
            BigDecimal result = calculateExpression();
            expression = new StringBuilder(result.toString());
            current = new StringBuilder();
            
            // 重置结果状态
            showResult.setValue(false);
        }

        // 将当前数字和操作符添加到表达式（如果当前数字不为空）
        if (current.length() > 0) {
            expression.append(current).append(operator);
        } else if (expression.length() > 0) {
            // 如果当前数字为空但表达式不为空，确保表达式末尾是操作符
            char lastChar = expression.charAt(expression.length() - 1);
            if (lastChar != '+' && lastChar != '-') {
                expression.append(operator);
            } else {
                // 如果末尾已经是操作符，替换为新的操作符
                expression.setCharAt(expression.length() - 1, operator.charAt(0));
            }
        } else {
            // 如果表达式和当前数字都为空，添加0和操作符
            expression.append("0").append(operator);
        }

        // 重置当前数字输入
        current = new StringBuilder();

        expressionBuilder.setValue(expression);
        amountBuilder.setValue(current);
        
        // 设置显示计算结果为false
        showResult.setValue(false);

        // 更新显示
        updateAmountDisplay();
    }

    /**
     * 删除最后一个字符
     */
    public void deleteLastCharacter() {
        Boolean isShowResult = showResult.getValue();
        StringBuilder expression = expressionBuilder.getValue();
        StringBuilder current = amountBuilder.getValue();
        
        if (expression == null) expression = new StringBuilder();
        if (current == null) current = new StringBuilder();

        // 处理结果显示状态下的删除操作
        if (isShowResult != null && isShowResult) {
            BigDecimal result = calculateExpression();
            String resultStr = result.toString();
            
            // 删除结果的最后一位字符
            if (resultStr.length() > 1) {
                current = new StringBuilder(resultStr.substring(0, resultStr.length() - 1));
            } else {
                current = new StringBuilder();
            }
            
            // 重置表达式和结果显示状态
            expression = new StringBuilder();
            showResult.setValue(false);
        } 
        // 处理正常状态下的删除操作
        else {
            // 优先删除当前输入的最后一位字符
            if (current.length() > 0) {
                current.deleteCharAt(current.length() - 1);
            } 
            // 如果当前输入为空，删除表达式的最后一位字符
            else if (expression.length() > 0) {
                expression.deleteCharAt(expression.length() - 1);
            }
        }

        // 更新状态
        expressionBuilder.setValue(expression);
        amountBuilder.setValue(current);
        updateAmountDisplay();
    }

    /**
     * 计算表达式的结果
     * @return 计算结果
     */
    public BigDecimal calculateExpression() {
        StringBuilder expression = expressionBuilder.getValue();
        StringBuilder current = amountBuilder.getValue();

        if (expression == null) expression = new StringBuilder();
        if (current == null) current = new StringBuilder();

        String expr = expression.toString();
        if (expr.isEmpty()) {
            if (current.length() > 0) {
                try {
                    return new BigDecimal(current.toString());
                } catch (NumberFormatException e) {
                    return BigDecimal.ZERO;
                }
            } else {
                return BigDecimal.ZERO;
            }
        }

        // 添加当前正在输入的数字到表达式
        String fullExpr = expr;
        if (current.length() > 0) {
            fullExpr = expr + current.toString();
        } else {
            // 如果当前数字为空，检查表达式末尾是否为操作符
            if (expr.length() > 0) {
                char lastChar = expr.charAt(expr.length() - 1);
                if (lastChar == '+' || lastChar == '-') {
                    fullExpr = expr + "0";
                }
            }
        }

        try {
            // 简单的表达式计算实现
            return evaluateExpression(fullExpr);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * 计算简单表达式
     * @param expression 表达式字符串
     * @return 计算结果
     */
    private BigDecimal evaluateExpression(String expression) {
        // 移除空格
        expression = expression.replaceAll("\\s+", "");

        // 如果没有操作符，直接返回数字
        if (!expression.contains("+") && !expression.contains("-")) {
            return new BigDecimal(expression.isEmpty() ? "0" : expression);
        }

        BigDecimal result = BigDecimal.ZERO;
        StringBuilder currentNumber = new StringBuilder();
        char lastOperator = '+'; // 默认第一个数字是加法

        for (int i = 0; i < expression.length(); i++) {
            char ch = expression.charAt(i);

            if (Character.isDigit(ch) || ch == '.') {
                currentNumber.append(ch);
            } else if (ch == '+' || ch == '-') {
                if (currentNumber.length() > 0) {
                    BigDecimal num = new BigDecimal(currentNumber.toString());
                    if (lastOperator == '+') {
                        result = result.add(num);
                    } else if (lastOperator == '-') {
                        result = result.subtract(num);
                    }
                }
                lastOperator = ch;
                currentNumber.setLength(0); // 清空而不是重新创建
            }
        }

        // 处理最后一个数字
        if (currentNumber.length() > 0) {
            BigDecimal num = new BigDecimal(currentNumber.toString());
            if (lastOperator == '+') {
                result = result.add(num);
            } else if (lastOperator == '-') {
                result = result.subtract(num);
            }
        }

        return result;
    }

    /**
     * 更新金额显示
     */
    private void updateAmountDisplay() {
        Boolean isShowResult = showResult.getValue();
        if (isShowResult != null && isShowResult) {
            // 如果需要显示计算结果
            BigDecimal result = calculateExpression();
            amountDisplay.setValue(result.toString());
            return;
        }
        
        StringBuilder expression = expressionBuilder.getValue();
        StringBuilder current = amountBuilder.getValue();

        if (expression == null) expression = new StringBuilder();
        if (current == null) current = new StringBuilder();

        // 显示表达式和当前输入的数字
        String displayText = expression.toString() + current.toString();
        if (displayText.isEmpty()) {
            displayText = "";
        }
        
        amountDisplay.setValue(displayText);
    }

    /**
     * 重置表单
     */
    public void resetForm() {
        amountBuilder.setValue(new StringBuilder());
        expressionBuilder.setValue(new StringBuilder());
        amountDisplay.setValue("");
        selectedDate.setValue(Calendar.getInstance());
        selectedCategory.setValue(null);
        selectedSubCategory.setValue(null);
        merchant.setValue("");
        remark.setValue("");
        orderNumber.setValue("");
        refundAmount.setValue(BigDecimal.ZERO);
        showResult.setValue(false);
    }

    /**
     * 显示计算结果
     */
    public void showCalculationResult() {
        showResult.setValue(true);
        updateAmountDisplay();
    }
    
    /**
     * 检查表达式是否包含操作符
     * @return true表示包含操作符
     */
    public boolean hasOperator() {
        StringBuilder expression = expressionBuilder.getValue();
        if (expression == null) return false;
        
        String expr = expression.toString();
        return expr.contains("+") || expr.contains("-");
    }
    
    /**
     * 检查是否可以选择分类
     * @return true表示可以选择
     */
    public boolean canSelectCategory() {
        return selectedCategory.getValue() != null;
    }

    /**
     * 检查金额是否有效
     * @return true表示有效
     */
    public boolean isAmountValid() {
        BigDecimal amount = calculateExpression();
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 创建账单对象
     * @return 账单对象
     */
    public Bill createBill() {
        Bill bill = new Bill();

        BigDecimal original = calculateExpression();
        BigDecimal refund = refundAmount.getValue() != null ? refundAmount.getValue() : BigDecimal.ZERO;
        BigDecimal finalAmount = original.subtract(refund);

        bill.setAmount(finalAmount);
        bill.setOriginalAmount(original);
        bill.setRefundAmount(refund);

        BillType type = billType.getValue();
        bill.setType(type != null ? type : BillType.EXPENSE);

        Category category = selectedCategory.getValue();
        if (category != null) {
            bill.setCategoryId(category.getId());
            bill.setCategoryName(category.getName());
            bill.setCategoryIcon(category.getCategoryIcon());
        }

        Category.SubCategory subCategory = selectedSubCategory.getValue();
        if (subCategory != null) {
            bill.setSubCategoryId(subCategory.getId());
            bill.setSubCategoryName(subCategory.getName());
            // 如果子分类没有图标，则使用主分类的图标
            if (subCategory.getCategoryIcon() != null && !subCategory.getCategoryIcon().isEmpty()) {
                bill.setCategoryIcon(subCategory.getCategoryIcon());
            } else if (category != null) {
                bill.setCategoryIcon(category.getCategoryIcon());
            }
        }

        bill.setMerchant(merchant.getValue());
        bill.setRemark(remark.getValue());
        bill.setOrderNumber(orderNumber.getValue());

        Calendar date = selectedDate.getValue();
        bill.setBillTime(date != null ? date.getTime() : new Date());

        bill.setPaymentMethod("手动记账");
        bill.setCreateTime(new Date());
        bill.setUpdateTime(new Date());

        return bill;
    }

    /**
     * 从Bill对象填充数据
     * @param bill 账单对象
     */
    public void populateFromBill(Bill bill) {
        if (bill == null) return;

        // Set amount
        if (bill.getAmount() != null) {
            amountBuilder.setValue(new StringBuilder(bill.getAmount().toString()));
            expressionBuilder.setValue(new StringBuilder());
            updateAmountDisplay();
        }

        // Set type
        setBillType(bill.getType() != null ? bill.getType() : BillType.EXPENSE);

        // Set merchant, remark, etc.
        if (bill.getMerchant() != null) merchant.setValue(bill.getMerchant());
        if (bill.getRemark() != null) remark.setValue(bill.getRemark());
        if (bill.getOrderNumber() != null) orderNumber.setValue(bill.getOrderNumber());
        
        if (bill.getRefundAmount() != null) refundAmount.setValue(bill.getRefundAmount());
        // Set date
        if (bill.getBillTime() != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(bill.getBillTime());
            selectedDate.setValue(calendar);
        }
        
        // 设置待选中的分类ID
        this.pendingCategoryId = bill.getCategoryId();
        this.pendingSubCategoryId = bill.getSubCategoryId();
        
        // 尝试立即选中（如果分类已加载）
        if (categories.getValue() != null) {
            trySelectPendingCategory(categories.getValue());
        }
    }
    
    /**
     * 尝试根据pending ID选中分类
     */
    private void trySelectPendingCategory(List<Category> categoryList) {
        if (pendingCategoryId != null) {
            for (Category c : categoryList) {
                if (c.getId() == pendingCategoryId) {
                    setSelectedCategory(c);
                    if (pendingSubCategoryId != null && c.getSubCategories() != null) {
                        for (Category.SubCategory sc : c.getSubCategories()) {
                            if (sc.getId() == pendingSubCategoryId) {
                                setSelectedSubCategory(sc);
                                break;
                            }
                        }
                    }
                    // 清除pending状态，防止重复选中
                    pendingCategoryId = null;
                    pendingSubCategoryId = null;
                    break;
                }
            }
        }
    }

    /**
     * 保存账单
     */
    public void saveBill() {
        // 验证表单数据
        if (!canSelectCategory()) {
            errorMessage.setValue("请选择分类");
            return;
        }

        if (!isAmountValid()) {
            errorMessage.setValue("请输入有效的金额");
            return;
        }

        Bill bill = createBill();
        saveTrigger.setValue(bill);
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final Application application;

        public Factory(Application application) {
            this.application = application;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(ManualBillingViewModel.class)) {
                return (T) new ManualBillingViewModel(application);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
