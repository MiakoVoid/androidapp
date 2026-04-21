package com.example.greenfinance.presentation.bill.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;

import java.math.BigDecimal;

/**
 * 账单详情 ViewModel
 * 负责处理账单详情的业务逻辑
 */
public class BillDetailViewModel extends AndroidViewModel {

    public static final int REFUND_IDLE = 0;
    public static final int REFUND_LOADING = 1;

    private final BillRepositoryImpl billRepository;
    private final MutableLiveData<Bill> bill = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deleted = new MutableLiveData<>();
    private final MutableLiveData<Integer> refundState = new MutableLiveData<>(REFUND_IDLE);

    public BillDetailViewModel(@NonNull Application application) {
        super(application);
        this.billRepository = BillRepositoryImpl.getInstance(application);
    }

    /**
     * 加载账单详情
     * @param id 账单 ID
     */
    public void load(long id) {
        observeOnce(billRepository.getBillDetail(id), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                bill.setValue(response.getData());
            } else {
                message.setValue("获取账单失败");
            }
        });
    }

    /**
     * 更新账单
     * @param updatedBill 更新后的账单对象
     */
    public void update(Bill updatedBill) {
        observeOnce(billRepository.updateBill(updatedBill), response -> {
            if (response != null && response.isSuccess()) {
                bill.setValue(updatedBill);
                // 自动保存不显示成功提示，避免 UI 刷新过于频繁
            } else {
                String msg = response != null ? response.getMessage() : "保存失败";
                message.setValue(msg);
            }
        });
    }

    /**
     * 删除账单
     * @param id 账单 ID
     */
    public void delete(long id) {
        observeOnce(billRepository.deleteBill(id), response -> {
            if (response != null && response.isSuccess()) {
                deleted.setValue(true);
                message.setValue("删除成功");
            } else {
                String msg = response != null ? response.getMessage() : "删除失败";
                message.setValue(msg);
            }
        });
    }

    /**
     * 退款操作
     * @param amount 退款金额
     */
    public void refund(BigDecimal amount) {
        if (bill.getValue() == null) {
            message.setValue("账单数据为空");
            return;
        }

        refundState.setValue(REFUND_LOADING);

        Bill current = bill.getValue();
        BigDecimal original = current.getOriginalAmount() != null ? current.getOriginalAmount() : current.getAmount();
        if (original == null) {
            original = BigDecimal.ZERO;
        }
        
        BigDecimal refunded = current.getRefundAmount() != null ? current.getRefundAmount() : BigDecimal.ZERO;
        if (refunded.compareTo(BigDecimal.ZERO) < 0) {
            refunded = BigDecimal.ZERO;
        }

        // 检查退款金额是否超过剩余可退金额
        BigDecimal remain = original.subtract(refunded);
        if (amount.compareTo(remain) > 0) {
            message.setValue("退款金额不能超过剩余可退金额");
            refundState.setValue(REFUND_IDLE);
            return;
        }

        // 创建更新后的账单
        Bill updated = copyBill(current);
        updated.setRefundAmount(refunded.add(amount));
        updated.setAmount(original.subtract(refunded.add(amount)));

        observeOnce(billRepository.updateBill(updated), response -> {
            refundState.setValue(REFUND_IDLE);
            if (response != null && response.isSuccess()) {
                bill.setValue(updated);
                message.setValue("退款成功");
            } else {
                String msg = response != null ? response.getMessage() : "退款失败";
                message.setValue(msg);
            }
        });
    }

    /**
     * 复制账单对象
     */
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

    /**
     * 一次性观察 LiveData
     */
    private <T> void observeOnce(LiveData<T> liveData, androidx.lifecycle.Observer<T> observer) {
        if (liveData == null || observer == null) {
            return;
        }
        androidx.lifecycle.Observer<T> wrapper = new androidx.lifecycle.Observer<T>() {
            @Override
            public void onChanged(T t) {
                observer.onChanged(t);
                liveData.removeObserver(this);
            }
        };
        liveData.observeForever(wrapper);
    }

    // Getters
    public LiveData<Bill> getBill() {
        return bill;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<Boolean> getDeleted() {
        return deleted;
    }

    public LiveData<Integer> getRefundState() {
        return refundState;
    }
}
