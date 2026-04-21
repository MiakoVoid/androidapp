package com.example.greenfinance.presentation.bill.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.BillDateGroupUtil;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillHeader;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.Category;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BillAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> items = new ArrayList<>();
    private OnBillClickListener onBillClickListener;
    
    // 构造函数
    public BillAdapter() {
    }

    public BillAdapter(OnBillClickListener onBillClickListener) {
        this.onBillClickListener = onBillClickListener;
    }

    // 设置数据并按日期分组
    public void setBills(List<Bill> bills) {
        List<Object> newItems = new ArrayList<>();
        if (bills != null) {
            newItems.addAll(BillDateGroupUtil.groupBillsByDate(bills));
        }
        submitItems(newItems);
    }

    public void setBillsFlat(List<Bill> bills) {
        List<Object> newItems = new ArrayList<>();
        if (bills != null) {
            newItems.addAll(bills);
        }
        submitItems(newItems);
    }

    private final java.util.concurrent.Executor diffExecutor = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());

    private void submitItems(List<Object> newItems) {
        final List<Object> oldItems = new ArrayList<>(items);
        diffExecutor.execute(() -> {
            DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
                @Override
                public int getOldListSize() {
                    return oldItems.size();
                }

                @Override
                public int getNewListSize() {
                    return newItems.size();
                }

                @Override
                public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                    Object oldItem = oldItems.get(oldItemPosition);
                    Object newItem = newItems.get(newItemPosition);
                    if (oldItem instanceof Bill && newItem instanceof Bill) {
                        return ((Bill) oldItem).getId().equals(((Bill) newItem).getId());
                    } else if (oldItem instanceof BillHeader && newItem instanceof BillHeader) {
                        return Objects.equals(((BillHeader) oldItem).getDateText(), ((BillHeader) newItem).getDateText());
                    }
                    return false;
                }

                @Override
                public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                    Object oldItem = oldItems.get(oldItemPosition);
                    Object newItem = newItems.get(newItemPosition);
                    if (oldItem instanceof Bill && newItem instanceof Bill) {
                        Bill b1 = (Bill) oldItem;
                        Bill b2 = (Bill) newItem;
                        return Objects.equals(b1.getAmount(), b2.getAmount())
                                && Objects.equals(b1.getMerchant(), b2.getMerchant())
                                && Objects.equals(b1.getRemark(), b2.getRemark())
                                && Objects.equals(b1.getType(), b2.getType())
                                && Objects.equals(b1.getCategoryId(), b2.getCategoryId())
                                && Objects.equals(b1.getBillTime(), b2.getBillTime());
                    } else if (oldItem instanceof BillHeader && newItem instanceof BillHeader) {
                        BillHeader h1 = (BillHeader) oldItem;
                        BillHeader h2 = (BillHeader) newItem;
                        return Objects.equals(h1.getDateText(), h2.getDateText())
                                && Objects.equals(h1.getIncome(), h2.getIncome())
                                && Objects.equals(h1.getExpense(), h2.getExpense());
                    }
                    return false;
                }
            });
            
            mainHandler.post(() -> {
                items.clear();
                items.addAll(newItems);
                result.dispatchUpdatesTo(this);
            });
        });
    }

    public void appendBillsFlat(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) {
            return;
        }
        int start = items.size();
        items.addAll(bills);
        notifyItemRangeInserted(start, bills.size());
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof BillHeader) {
            return TYPE_HEADER;
        } else {
            return TYPE_ITEM;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bill_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bill, parent, false);
            return new BillViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            BillHeader header = (BillHeader) items.get(position);
            ((HeaderViewHolder) holder).bind(header);
        } else if (holder instanceof BillViewHolder) {
            Bill bill = (Bill) items.get(position);
            ((BillViewHolder) holder).bind(bill, onBillClickListener);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static final class BillItemUiModel {
        private final String categoryText;
        private final String merchantText;
        private final String timeText;
        private final String remarkText;
        private final boolean showRemark;
        private final String amountText;
        private final int amountColorRes;
        private final boolean showRefundTag;
        private final String refundTagText;
        private final boolean showOriginalAmount;
        private final String originalAmountText;

        public BillItemUiModel(
                String categoryText,
                String merchantText,
                String timeText,
                String remarkText,
                boolean showRemark,
                String amountText,
                int amountColorRes,
                boolean showRefundTag,
                String refundTagText,
                boolean showOriginalAmount,
                String originalAmountText
        ) {
            this.categoryText = categoryText;
            this.merchantText = merchantText;
            this.timeText = timeText;
            this.remarkText = remarkText;
            this.showRemark = showRemark;
            this.amountText = amountText;
            this.amountColorRes = amountColorRes;
            this.showRefundTag = showRefundTag;
            this.refundTagText = refundTagText;
            this.showOriginalAmount = showOriginalAmount;
            this.originalAmountText = originalAmountText;
        }

        public String getCategoryText() { return categoryText; }
        public String getMerchantText() { return merchantText; }
        public String getTimeText() { return timeText; }
        public String getRemarkText() { return remarkText; }
        public boolean isShowRemark() { return showRemark; }
        public String getAmountText() { return amountText; }
        public int getAmountColorRes() { return amountColorRes; }
        public boolean isShowRefundTag() { return showRefundTag; }
        public String getRefundTagText() { return refundTagText; }
        public boolean isShowOriginalAmount() { return showOriginalAmount; }
        public String getOriginalAmountText() { return originalAmountText; }
    }

    public static BillItemUiModel buildBillItemUiModel(Bill bill) {
        if (bill == null) {
            return new BillItemUiModel("", "", "", "", false, "¥0.00", R.color.text_primary, false, "", false, "");
        }

        String merchant = bill.getMerchant();
        merchant = merchant != null ? merchant : "";

        String category = bill.getFullCategoryName();
        category = category != null ? category : "";

        String timeText = "";
        if (bill.getBillTime() != null) {
            java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.CHINA);
            timeText = timeFormat.format(bill.getBillTime());
        }

        String remark = bill.getRemark();
        if (remark != null) {
            remark = remark.trim();
        }
        boolean showRemark = remark != null && !remark.isEmpty();
        String remarkText = showRemark ? remark : "";

        boolean isExpense = bill.getType() == BillType.EXPENSE;
        int amountColorRes = isExpense ? R.color.expense_color : R.color.income_color;

        BigDecimal amount = bill.getAmount() != null ? bill.getAmount() : BigDecimal.ZERO;
        String amountText = formatMoneyWithSymbol(amount);

        BigDecimal refund = bill.getRefundAmount() != null ? bill.getRefundAmount() : BigDecimal.ZERO;
        boolean showRefundTag = refund.compareTo(BigDecimal.ZERO) > 0;
        String refundTagText = showRefundTag ? ("退" + formatMoney(refund)) : "";

        BigDecimal original = bill.getOriginalAmount();
        boolean showOriginalAmount = showRefundTag && original != null;
        String originalAmountText = showOriginalAmount ? formatMoneyWithSymbol(original) : "";

        return new BillItemUiModel(
                category,
                merchant,
                timeText,
                remarkText,
                showRemark,
                amountText,
                amountColorRes,
                showRefundTag,
                refundTagText,
                showOriginalAmount,
                originalAmountText
        );
    }

    public static String formatMoney(BigDecimal value) {
        BigDecimal safe = value != null ? value : BigDecimal.ZERO;
        DecimalFormat format = new DecimalFormat("#,##0.00");
        return format.format(safe);
    }

    public static String formatMoneyWithSymbol(BigDecimal value) {
        BigDecimal safe = value != null ? value : BigDecimal.ZERO;
        DecimalFormat format = new DecimalFormat("¥#,##0.00");
        return format.format(safe);
    }

    // Header ViewHolder
    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvHeaderDate;
        private TextView tvHeaderIncome;
        private TextView tvHeaderExpense;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeaderDate = itemView.findViewById(R.id.tv_header_date);
            tvHeaderIncome = itemView.findViewById(R.id.tv_header_income);
            tvHeaderExpense = itemView.findViewById(R.id.tv_header_expense);
        }

        public void bind(BillHeader header) {
            tvHeaderDate.setText(header.getDateText());
            
            // 格式化收入和支出金额
            String incomeText = "收：¥" + formatMoney(header.getIncome());
            String expenseText = "支：¥" + formatMoney(header.getExpense());
            
            tvHeaderIncome.setText(incomeText);
            tvHeaderExpense.setText(expenseText);
        }
    }

    // Bill Item ViewHolder
    public static class BillViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategoryIcon;
        private TextView tvMerchant;
        private TextView tvAmount;
        private TextView tvOriginalAmount;
        private TextView tvCategory;
        private TextView tvRefundTag;
        private TextView tvTime;
        private TextView tvRemark;
        private com.google.android.material.checkbox.MaterialCheckBox cbSelect;

        public BillViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvMerchant = itemView.findViewById(R.id.tv_merchant);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvOriginalAmount = itemView.findViewById(R.id.tv_original_amount);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvRefundTag = itemView.findViewById(R.id.tv_refund_tag);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvRemark = itemView.findViewById(R.id.tv_remark);
            cbSelect = itemView.findViewById(R.id.cb_select);
        }

        public void bind(Bill bill, OnBillClickListener listener) {
            bind(bill, listener, null, false, false);
        }

        public void bind(Bill bill, OnBillClickListener listener, OnBillLongClickListener longClickListener, boolean isSelectionMode, boolean isSelected) {
            BillItemUiModel ui = buildBillItemUiModel(bill);

            if (ivCategoryIcon != null) {
                IconUtils.loadIcon(itemView.getContext(), ivCategoryIcon, bill != null ? bill.getCategoryIcon() : null);
            }
            tvCategory.setText(ui.getCategoryText());
            tvMerchant.setText(ui.getMerchantText());
            tvTime.setText(ui.getTimeText());

            tvAmount.setText(ui.getAmountText());
            tvAmount.setTextColor(ContextCompat.getColor(itemView.getContext(), ui.getAmountColorRes()));

            if (ui.isShowRefundTag()) {
                tvRefundTag.setVisibility(View.VISIBLE);
                tvRefundTag.setText(ui.getRefundTagText());
            } else {
                tvRefundTag.setVisibility(View.GONE);
                tvRefundTag.setText("");
            }

            if (ui.isShowOriginalAmount()) {
                tvOriginalAmount.setVisibility(View.VISIBLE);
                tvOriginalAmount.setText(ui.getOriginalAmountText());
                tvOriginalAmount.setPaintFlags(tvOriginalAmount.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                tvOriginalAmount.setVisibility(View.GONE);
                tvOriginalAmount.setText("");
                tvOriginalAmount.setPaintFlags(tvOriginalAmount.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }

            if (ui.isShowRemark()) {
                tvRemark.setVisibility(View.VISIBLE);
                tvRemark.setText(ui.getRemarkText());
            } else {
                tvRemark.setVisibility(View.GONE);
                tvRemark.setText("");
            }

            if (cbSelect != null) {
                cbSelect.setVisibility(isSelectionMode ? View.VISIBLE : View.GONE);
                cbSelect.setChecked(isSelected);
                cbSelect.setClickable(false); // Let item click handle it
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBillClick(bill);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onBillLongClick(bill);
                    return true;
                }
                return false;
            });
        }
    }

    public interface OnBillClickListener {
        void onBillClick(Bill bill);
    }

    public interface OnBillLongClickListener {
        void onBillLongClick(Bill bill);
    }
}
