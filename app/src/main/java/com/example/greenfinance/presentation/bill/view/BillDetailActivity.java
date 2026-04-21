package com.example.greenfinance.presentation.bill.view;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.presentation.bill.viewmodel.BillDetailViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    private long billId;
    private BillDetailViewModel viewModel;

    private MaterialToolbar toolbar;
    private TextView tvAmountActual;
    private ImageView ivCategoryIcon;
    private EditText etAmountOriginal;
    private EditText etAmountRefund;
    private View rowCategory;
    private TextView tvCategoryValue;
    private View rowTime;
    private TextView tvTimeValue;
    private EditText etMerchant;
    private EditText etPaymentMethod;
    private EditText etOrderNumber;
    private EditText etRemark;
    private MaterialButton btnRefund;
    private MaterialButton btnDelete;

    private Bill currentBill;
    private boolean binding = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable saveRunnable = this::saveNow;
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        billId = getIntent().getLongExtra("id", -1);
        if (billId == -1) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(BillDetailViewModel.class);
        initViews();
        setupToolbar();
        setupListeners();
        setupObservers();
        viewModel.load(billId);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvAmountActual = findViewById(R.id.tv_amount_actual);
        ivCategoryIcon = findViewById(R.id.iv_category_icon);
        etAmountOriginal = findViewById(R.id.et_amount_original);
        etAmountRefund = findViewById(R.id.et_amount_refund);
        rowCategory = findViewById(R.id.row_category);
        tvCategoryValue = findViewById(R.id.tv_category_value);
        rowTime = findViewById(R.id.row_time);
        tvTimeValue = findViewById(R.id.tv_time_value);
        etMerchant = findViewById(R.id.et_merchant);
        etPaymentMethod = findViewById(R.id.et_payment_method);
        etOrderNumber = findViewById(R.id.et_order_number);
        etRemark = findViewById(R.id.et_remark);
        btnRefund = findViewById(R.id.btn_refund);
        btnDelete = findViewById(R.id.btn_delete);
    }

    private void setupToolbar() {
        toolbar.inflateMenu(R.menu.menu_bill_detail);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(this::onToolbarMenuItemClick);
    }

    private boolean onToolbarMenuItemClick(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            showDeleteConfirm();
            return true;
        }
        return false;
    }

    private void setupListeners() {
        btnRefund.setOnClickListener(v -> showRefundDialog());
        btnDelete.setOnClickListener(v -> showDeleteConfirm());

        etAmountOriginal.addTextChangedListener(simpleWatcher(this::scheduleSave));
        etAmountRefund.addTextChangedListener(simpleWatcher(this::scheduleSave));
        etMerchant.addTextChangedListener(simpleWatcher(this::scheduleSave));
        etPaymentMethod.addTextChangedListener(simpleWatcher(this::scheduleSave));
        etOrderNumber.addTextChangedListener(simpleWatcher(this::scheduleSave));
        etRemark.addTextChangedListener(simpleWatcher(this::scheduleSave));

        View.OnFocusChangeListener focusListener = (v, hasFocus) -> {
            if (!hasFocus) {
                scheduleSaveImmediate();
            }
        };
        etAmountOriginal.setOnFocusChangeListener(focusListener);
        etAmountRefund.setOnFocusChangeListener(focusListener);
        etMerchant.setOnFocusChangeListener(focusListener);
        etPaymentMethod.setOnFocusChangeListener(focusListener);
        etOrderNumber.setOnFocusChangeListener(focusListener);
        etRemark.setOnFocusChangeListener(focusListener);

        rowCategory.setOnClickListener(v -> showCategoryPicker());
        rowTime.setOnClickListener(v -> showDateTimePicker());
    }

    private void setupObservers() {
        viewModel.getBill().observe(this, bill -> {
            if (bill == null) {
                return;
            }
            currentBill = bill;
            bindBillToViews(bill);
        });

        viewModel.getMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                View root = findViewById(android.R.id.content);
                Snackbar.make(root, msg, Snackbar.LENGTH_SHORT).show();
            }
        });

        viewModel.getDeleted().observe(this, deleted -> {
            if (deleted != null && deleted) {
                setResult(RESULT_OK);
                finish();
            }
        });

        viewModel.getRefundState().observe(this, state -> {
            boolean loading = state != null && state == BillDetailViewModel.REFUND_LOADING;
            btnRefund.setEnabled(!loading);
            btnDelete.setEnabled(!loading);
            btnRefund.setText(loading ? "退款中…" : "退款");
        });
    }

    private void bindBillToViews(Bill bill) {
        binding = true;
        try {
            BigDecimal original = bill.getOriginalAmount() != null ? bill.getOriginalAmount() : bill.getAmount();
            if (original == null) {
                original = BigDecimal.ZERO;
            }
            BigDecimal refund = bill.getRefundAmount() != null ? bill.getRefundAmount() : BigDecimal.ZERO;
            if (refund.compareTo(BigDecimal.ZERO) < 0) {
                refund = BigDecimal.ZERO;
            }
            if (refund.compareTo(original) > 0) {
                refund = original;
            }
            BigDecimal actual = original.subtract(refund);

            setTextIfChanged(etAmountOriginal, formatMoney(original));
            setTextIfChanged(etAmountRefund, formatMoney(refund));
            setTextIfChanged(tvAmountActual, "¥" + formatMoney(actual));

            if (ivCategoryIcon != null) {
                IconUtils.loadIcon(this, ivCategoryIcon, bill.getCategoryIcon());
            }
            setTextIfChanged(tvCategoryValue, bill.getFullCategoryName() != null ? bill.getFullCategoryName() : "-");

            Date time = bill.getBillTime();
            setTextIfChanged(tvTimeValue, time != null ? dateTimeFormat.format(time) : "-");

            setTextIfChanged(etMerchant, bill.getMerchant() != null ? bill.getMerchant() : "");
            setTextIfChanged(etPaymentMethod, bill.getPaymentMethod() != null ? bill.getPaymentMethod() : "");
            setTextIfChanged(etOrderNumber, bill.getOrderNumber() != null ? bill.getOrderNumber() : "");
            setTextIfChanged(etRemark, bill.getRemark() != null ? bill.getRemark() : "");
        } finally {
            binding = false;
        }
    }

    private void setTextIfChanged(TextView view, String text) {
        if (view == null || text == null) return;
        String current = view.getText().toString();
        if (!current.equals(text)) {
            // 如果是 EditText 且正在编辑，则跳过更新以避免光标跳动
            if (view instanceof EditText && view.hasFocus()) {
                return;
            }
            view.setText(text);
        }
    }

    private TextWatcher simpleWatcher(Runnable onChanged) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!binding) {
                    onChanged.run();
                }
            }
        };
    }

    private void scheduleSave() {
        handler.removeCallbacks(saveRunnable);
        handler.postDelayed(saveRunnable, 600);
    }

    private void scheduleSaveImmediate() {
        handler.removeCallbacks(saveRunnable);
        handler.post(saveRunnable);
    }

    private void saveNow() {
        if (binding || currentBill == null || currentBill.getId() == null) {
            return;
        }
        BigDecimal original = parseMoney(etAmountOriginal.getText() != null ? etAmountOriginal.getText().toString() : null);
        BigDecimal refund = parseMoney(etAmountRefund.getText() != null ? etAmountRefund.getText().toString() : null);
        if (original == null) {
            showInlineMessage("原始金额格式错误");
            return;
        }
        if (refund == null) {
            refund = BigDecimal.ZERO;
        }
        if (refund.compareTo(BigDecimal.ZERO) < 0) {
            refund = BigDecimal.ZERO;
        }
        if (refund.compareTo(original) > 0) {
            refund = original;
        }
        BigDecimal actual = original.subtract(refund);

        Bill updated = copyBill(currentBill);
        updated.setOriginalAmount(original);
        updated.setRefundAmount(refund);
        updated.setAmount(actual);
        updated.setMerchant(etMerchant.getText() != null ? etMerchant.getText().toString().trim() : null);
        updated.setPaymentMethod(etPaymentMethod.getText() != null ? etPaymentMethod.getText().toString().trim() : null);
        updated.setOrderNumber(etOrderNumber.getText() != null ? etOrderNumber.getText().toString().trim() : null);
        updated.setRemark(etRemark.getText() != null ? etRemark.getText().toString().trim() : null);

        viewModel.update(updated);
    }

    private void showCategoryPicker() {
        if (currentBill == null) {
            return;
        }
        CategoryPickerBottomSheet sheet = CategoryPickerBottomSheet.newInstance(
                currentBill.getType(),
                currentBill.getCategoryId() > 0 ? currentBill.getCategoryId() : null,
                currentBill.getSubCategoryId()
        );
        sheet.setOnCategorySelectedListener((mainCategory, subCategory) -> {
            if (currentBill == null) {
                return;
            }
            Bill updated = copyBill(currentBill);
            updated.setCategoryId(mainCategory.getId());
            updated.setCategoryName(mainCategory.getName());
            updated.setCategoryIcon(mainCategory.getCategoryIcon());
            if (subCategory != null) {
                updated.setSubCategoryId(subCategory.getId());
                updated.setSubCategoryName(subCategory.getName());
            } else {
                updated.setSubCategoryId(null);
                updated.setSubCategoryName(null);
            }
            currentBill = updated;
            bindBillToViews(updated);
            scheduleSaveImmediate();
        });
        sheet.show(getSupportFragmentManager(), "category_picker");
    }

    private void showDateTimePicker() {
        if (currentBill == null) {
            return;
        }
        Calendar cal = Calendar.getInstance();
        if (currentBill.getBillTime() != null) {
            cal.setTime(currentBill.getBillTime());
        }
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, y, m, d) -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (timeView, h, min) -> {
                Calendar newCal = Calendar.getInstance();
                newCal.set(Calendar.YEAR, y);
                newCal.set(Calendar.MONTH, m);
                newCal.set(Calendar.DAY_OF_MONTH, d);
                newCal.set(Calendar.HOUR_OF_DAY, h);
                newCal.set(Calendar.MINUTE, min);
                newCal.set(Calendar.SECOND, 0);
                newCal.set(Calendar.MILLISECOND, 0);
                Bill updated = copyBill(currentBill);
                updated.setBillTime(newCal.getTime());
                currentBill = updated;
                bindBillToViews(updated);
                scheduleSaveImmediate();
            }, hour, minute, true);
            timePickerDialog.show();
        }, year, month, day);
        datePickerDialog.show();
    }

    private void showDeleteConfirm() {
        new AlertDialog.Builder(this)
                .setTitle("删除账单")
                .setMessage("删除后无法恢复，确定删除吗？")
                .setPositiveButton("删除", (dialog, which) -> viewModel.delete(billId))
                .setNegativeButton("取消", null)
                .show();
    }

    private void showRefundDialog() {
        if (currentBill == null) {
            return;
        }
        View content = getLayoutInflater().inflate(R.layout.dialog_refund_input, null);
        EditText input = content.findViewById(R.id.et_refund_input);
        input.setHint("请输入本次退款金额");

        BigDecimal original = currentBill.getOriginalAmount() != null ? currentBill.getOriginalAmount() : currentBill.getAmount();
        if (original == null) {
            original = BigDecimal.ZERO;
        }
        BigDecimal refunded = currentBill.getRefundAmount() != null ? currentBill.getRefundAmount() : BigDecimal.ZERO;
        if (refunded.compareTo(BigDecimal.ZERO) < 0) {
            refunded = BigDecimal.ZERO;
        }
        BigDecimal remain = original.subtract(refunded);
        if (remain.compareTo(BigDecimal.ZERO) < 0) {
            remain = BigDecimal.ZERO;
        }

        new AlertDialog.Builder(this)
                .setTitle("确认退款")
                .setMessage("剩余可退：" + formatMoney(remain))
                .setView(content)
                .setPositiveButton("确认", (dialog, which) -> {
                    BigDecimal delta = parseMoney(input.getText() != null ? input.getText().toString() : null);
                    if (delta == null || delta.compareTo(BigDecimal.ZERO) <= 0) {
                        showInlineMessage("请输入正确的退款金额");
                        return;
                    }
                    viewModel.refund(delta);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showInlineMessage(String msg) {
        View root = findViewById(android.R.id.content);
        Snackbar.make(root, msg, Snackbar.LENGTH_SHORT).show();
    }

    private Bill copyBill(Bill src) {
        Bill b = new Bill();
        b.setId(src.getId());
        b.setUserId(src.getUserId());
        b.setAmount(src.getAmount());
        b.setOriginalAmount(src.getOriginalAmount());
        b.setRefundAmount(src.getRefundAmount());
        b.setType(src.getType());
        b.setCategoryId(src.getCategoryId());
        b.setSubCategoryId(src.getSubCategoryId());
        b.setCategoryName(src.getCategoryName());
        b.setSubCategoryName(src.getSubCategoryName());
        b.setMerchant(src.getMerchant());
        b.setRemark(src.getRemark());
        b.setOrderNumber(src.getOrderNumber());
        b.setCategoryIcon(src.getCategoryIcon());
        b.setBillTime(src.getBillTime());
        b.setPaymentMethod(src.getPaymentMethod());
        b.setCreateTime(src.getCreateTime());
        b.setUpdateTime(src.getUpdateTime());
        return b;
    }

    private BigDecimal parseMoney(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim();
        if (t.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(t);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatMoney(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        try {
            return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (Exception e) {
            return value.toPlainString();
        }
    }
}
