package com.example.greenfinance.presentation.bill.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class OcrResultConfirmActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_JSON = "extra_bill_json";

    private final Gson gson = ApiClient.getGson();
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    private BillRepositoryImpl billRepository;
    private Bill bill;

    private TextView tvTime;
    private TextInputEditText etAmount;
    private TextInputEditText etMerchant;
    private TextInputEditText etPaymentMethod;
    private TextInputEditText etOrderNumber;
    private TextInputEditText etRemark;
    private MaterialButton btnConfirm;
    private MaterialButton btnCancel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr_result_confirm);

        billRepository = BillRepositoryImpl.getInstance();

        bindViews();
        loadBillFromIntent();
        setupListeners();
        renderBill();
    }

    private void bindViews() {
        tvTime = findViewById(R.id.tv_time);
        etAmount = findViewById(R.id.et_amount);
        etMerchant = findViewById(R.id.et_merchant);
        etPaymentMethod = findViewById(R.id.et_payment_method);
        etOrderNumber = findViewById(R.id.et_order_number);
        etRemark = findViewById(R.id.et_remark);
        btnConfirm = findViewById(R.id.btn_confirm);
        btnCancel = findViewById(R.id.btn_cancel);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void loadBillFromIntent() {
        String json = getIntent() != null ? getIntent().getStringExtra(EXTRA_BILL_JSON) : null;
        if (TextUtils.isEmpty(json)) {
            bill = new Bill();
            bill.setType(1);
            bill.setBillTime(calendar.getTime());
            return;
        }
        try {
            bill = gson.fromJson(json, Bill.class);
        } catch (Exception e) {
            bill = new Bill();
        }
        if (bill.getBillTime() != null) {
            calendar.setTime(bill.getBillTime());
        } else {
            bill.setBillTime(calendar.getTime());
        }
        if (bill.getType() != 1 && bill.getType() != 2) {
            bill.setType(1);
        }
        if (bill.getAmount() == null && bill.getOriginalAmount() != null) {
            bill.setAmount(bill.getOriginalAmount());
        }
    }

    private void setupListeners() {
        if (tvTime != null) {
            tvTime.setOnClickListener(v -> showDateTimePicker());
        }
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> submit());
        }
    }

    private void renderBill() {
        if (tvTime != null) {
            tvTime.setText(dateTimeFormat.format(calendar.getTime()));
        }
        if (etAmount != null) {
            BigDecimal amount = bill.getAmount();
            etAmount.setText(amount != null ? amount.toPlainString() : "");
        }
        if (etMerchant != null) {
            etMerchant.setText(bill.getMerchant() != null ? bill.getMerchant() : "");
        }
        if (etPaymentMethod != null) {
            etPaymentMethod.setText(bill.getPaymentMethod() != null ? bill.getPaymentMethod() : "");
        }
        if (etOrderNumber != null) {
            etOrderNumber.setText(bill.getOrderNumber() != null ? bill.getOrderNumber() : "");
        }
        if (etRemark != null) {
            etRemark.setText(bill.getRemark() != null ? bill.getRemark() : "");
        }
    }

    private void showDateTimePicker() {
        DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            TimePickerDialog tp = new TimePickerDialog(this, (v, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);
                bill.setBillTime(calendar.getTime());
                if (tvTime != null) {
                    tvTime.setText(dateTimeFormat.format(calendar.getTime()));
                }
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            tp.show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }

    private void submit() {
        if (btnConfirm != null) {
            btnConfirm.setEnabled(false);
        }
        BigDecimal amount = parseAmount(etAmount);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            if (btnConfirm != null) {
                btnConfirm.setEnabled(true);
            }
            Toast.makeText(this, "请输入正确金额", Toast.LENGTH_SHORT).show();
            return;
        }
        bill.setAmount(amount);
        if (bill.getOriginalAmount() == null) {
            bill.setOriginalAmount(amount);
        }
        if (bill.getRefundAmount() == null) {
            bill.setRefundAmount(BigDecimal.ZERO);
        }
        if (etMerchant != null) {
            bill.setMerchant(String.valueOf(etMerchant.getText()).trim());
        }
        if (etPaymentMethod != null) {
            bill.setPaymentMethod(String.valueOf(etPaymentMethod.getText()).trim());
        }
        if (etOrderNumber != null) {
            bill.setOrderNumber(String.valueOf(etOrderNumber.getText()).trim());
        }
        if (etRemark != null) {
            bill.setRemark(String.valueOf(etRemark.getText()).trim());
        }
        bill.setBillTime(calendar.getTime());

        billRepository.saveBill(bill).observe(this, response -> {
            if (btnConfirm != null) {
                btnConfirm.setEnabled(true);
            }
            if (response != null && response.isSuccess()) {
                DataRefreshBus.notifyChanged();
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private BigDecimal parseAmount(EditText et) {
        if (et == null || et.getText() == null) {
            return null;
        }
        String s = et.getText().toString().trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }
}
