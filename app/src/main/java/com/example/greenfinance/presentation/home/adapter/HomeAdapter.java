package com.example.greenfinance.presentation.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.BillDateGroupUtil;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillHeader;
import com.example.greenfinance.presentation.bill.adapter.BillAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

public class HomeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_BILL_HEADER = 1;
    private static final int TYPE_BILL = 2;
    private static final int TYPE_EMPTY = 3; // 空状态视图类型

    private final List<Object> items = new ArrayList<>();
    private HeaderData headerData;
    private OnHeaderButtonClickListener headerButtonClickListener;
    private OnBillClickListener billClickListener;
    private boolean hasBills = true; // 默认有账单数据
    private boolean isSelectionMode = false;
    private final java.util.Set<Long> selectedIds = new java.util.HashSet<>();

    public interface OnHeaderButtonClickListener {
        void onManageBudgetClick();
    }

    public interface OnBillClickListener {
        void onBillClick(Bill bill);
        void onBillLongClick(Bill bill);
    }

    public HomeAdapter(OnHeaderButtonClickListener listener, OnBillClickListener billClickListener) {
        this.headerButtonClickListener = listener;
        this.billClickListener = billClickListener;
    }

    public void setSelectionMode(boolean mode) {
        if (this.isSelectionMode != mode) {
            this.isSelectionMode = mode;
            if (!mode) {
                selectedIds.clear();
            }
            notifyDataSetChanged();
        }
    }

    public boolean isSelectionMode() {
        return isSelectionMode;
    }

    public void toggleSelection(long billId) {
        if (selectedIds.contains(billId)) {
            selectedIds.remove(billId);
        } else {
            selectedIds.add(billId);
        }
        notifyDataSetChanged();
    }

    public List<Long> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    public void setHeaderData(HeaderData headerData) {
        HeaderData oldHeader = this.headerData;
        this.headerData = headerData;
        
        List<Object> oldItems = new ArrayList<>(items);
        if (items.isEmpty()) {
            items.add(headerData != null ? headerData : createDefaultHeaderData());
        } else {
            items.set(0, headerData != null ? headerData : createDefaultHeaderData());
        }
        dispatchDiff(oldItems, items);
    }

    public void setHasBills(boolean hasBills) {
        if (this.hasBills == hasBills) return;
        this.hasBills = hasBills;
        
        List<Object> oldItems = new ArrayList<>(items);
        updateItemsList();
        dispatchDiff(oldItems, items);
    }

    public void setItems(List<Object> groupedItems) {
        List<Object> oldItems = new ArrayList<>(items);
        items.clear();
        items.add(headerData != null ? headerData : createDefaultHeaderData());
        if (groupedItems.isEmpty()) {
            items.add(new EmptyStateData("暂无账单", "请开始记账"));
        } else {
            items.addAll(groupedItems);
        }
        dispatchDiff(oldItems, items);
    }

    public void setBills(List<Bill> bills) {
        List<Object> oldItems = new ArrayList<>(items);
        // 使用工具类对账单进行分组
        List<Object> groupedItems = BillDateGroupUtil.groupBillsByDate(bills);
        
        items.clear();
        items.add(headerData != null ? headerData : createDefaultHeaderData());
        if (groupedItems.isEmpty() && (bills == null || bills.isEmpty())) {
            // 如果没有账单数据，添加空状态视图
            items.add(new EmptyStateData("暂无账单", "请开始记账"));
        } else {
            items.addAll(groupedItems);
        }
        dispatchDiff(oldItems, items);
    }

    private HeaderData createDefaultHeaderData() {
        return new HeaderData("¥0.00", "¥0.00", "¥0.00", 0, 
                R.color.budget_sufficient, "请先设置预算");
    }

    private void updateItemsList() {
        if (items.isEmpty()) {
            items.add(headerData != null ? headerData : createDefaultHeaderData());
        } else {
            items.set(0, headerData != null ? headerData : createDefaultHeaderData());
        }
        
        // 如果没有账单数据且列表中没有空状态视图，则添加空状态视图
        if (!hasBills && (items.size() <= 1 || !(items.get(items.size() - 1) instanceof EmptyStateData))) {
            // 移除除了头部以外的所有项
            while (items.size() > 1) {
                items.remove(1);
            }
            // 添加空状态视图
            items.add(new EmptyStateData("暂无账单", "请开始记账"));
        }
    }

    private void dispatchDiff(List<Object> oldItems, List<Object> newItems) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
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
                
                if (oldItem.getClass() != newItem.getClass()) return false;
                
                if (oldItem instanceof Bill) {
                    return ((Bill) oldItem).getId().equals(((Bill) newItem).getId());
                } else if (oldItem instanceof BillHeader) {
                    return ((BillHeader) oldItem).getDateText().equals(((BillHeader) newItem).getDateText());
                } else if (oldItem instanceof HeaderData || oldItem instanceof EmptyStateData) {
                    return true; // 头部和空状态只有一个
                }
                return false;
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                Object oldItem = oldItems.get(oldItemPosition);
                Object newItem = newItems.get(newItemPosition);
                return oldItem.equals(newItem);
            }
        });
        diffResult.dispatchUpdatesTo(this);
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return TYPE_HEADER;
        } else {
            Object item = items.get(position);
            if (item instanceof BillHeader) {
                return TYPE_BILL_HEADER;
            } else if (item instanceof EmptyStateData) {
                return TYPE_EMPTY;
            } else {
                return TYPE_BILL;
            }
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_home_header, parent, false);
            return new HeaderViewHolder(view);
        } else if (viewType == TYPE_BILL_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bill_header, parent, false);
            return new BillAdapter.HeaderViewHolder(view);
        } else if (viewType == TYPE_EMPTY) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_empty_state, parent, false);
            return new EmptyStateViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bill, parent, false);
            return new BillAdapter.BillViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);
        
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((HeaderData) item);
        } else if (holder instanceof BillAdapter.HeaderViewHolder) {
            ((BillAdapter.HeaderViewHolder) holder).bind((BillHeader) item);
        } else if (holder instanceof EmptyStateViewHolder) {
            ((EmptyStateViewHolder) holder).bind((EmptyStateData) item);
        } else if (holder instanceof BillAdapter.BillViewHolder) {
            Bill bill = (Bill) item;
            ((BillAdapter.BillViewHolder) holder).bind(
                    bill,
                    bill1 -> {
                        if (billClickListener != null) {
                            billClickListener.onBillClick(bill1);
                        }
                    },
                    bill1 -> {
                        if (billClickListener != null) {
                            billClickListener.onBillLongClick(bill1);
                        }
                    },
                    isSelectionMode,
                    selectedIds.contains(bill.getId())
            );
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Getter
    public static class HeaderData {
        // Getters
        private String todayExpense;
        private String monthExpense;
        private String monthIncome;
        private int budgetProgress;
        private int budgetProgressColor;
        private String budgetUsageText;
        private boolean hasBudget; // 是否设置了预算

        public HeaderData(String todayExpense, String monthExpense, String monthIncome,
                          int budgetProgress, int budgetProgressColor, String budgetUsageText) {
            this.todayExpense = todayExpense;
            this.monthExpense = monthExpense;
            this.monthIncome = monthIncome;
            this.budgetProgress = budgetProgress;
            this.budgetProgressColor = budgetProgressColor;
            this.budgetUsageText = budgetUsageText;
            this.hasBudget = !"请先设置预算".equals(budgetUsageText);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            HeaderData that = (HeaderData) o;
            return budgetProgress == that.budgetProgress &&
                    budgetProgressColor == that.budgetProgressColor &&
                    hasBudget == that.hasBudget &&
                    java.util.Objects.equals(todayExpense, that.todayExpense) &&
                    java.util.Objects.equals(monthExpense, that.monthExpense) &&
                    java.util.Objects.equals(monthIncome, that.monthIncome) &&
                    java.util.Objects.equals(budgetUsageText, that.budgetUsageText);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(todayExpense, monthExpense, monthIncome, budgetProgress, budgetProgressColor, budgetUsageText, hasBudget);
        }
    }

    // 空状态数据类
    @Getter
    public static class EmptyStateData {
        private String title;
        private String message;

        public EmptyStateData(String title, String message) {
            this.title = title;
            this.message = message;
        }
    }

    class HeaderViewHolder extends RecyclerView.ViewHolder {
        // 财务概览视图
        private TextView tvTodayExpense;
        private TextView tvMonthExpense;
        private TextView tvMonthIncome;
        
        // 预算视图
        private LinearProgressIndicator budgetProgress;
        private TextView tvBudgetUsage;
        private MaterialButton btnManageBudget;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            
            // 初始化财务概览视图
            tvTodayExpense = itemView.findViewById(R.id.tv_today_expense);
            tvMonthExpense = itemView.findViewById(R.id.tv_month_expense);
            tvMonthIncome = itemView.findViewById(R.id.tv_month_income);
            
            // 初始化预算视图
            budgetProgress = itemView.findViewById(R.id.budget_progress);
            tvBudgetUsage = itemView.findViewById(R.id.tv_budget_usage);
            btnManageBudget = itemView.findViewById(R.id.btn_manage_budget);
            
            // 设置按钮点击监听器
            btnManageBudget.setOnClickListener(v -> {
                if (headerButtonClickListener != null) {
                    headerButtonClickListener.onManageBudgetClick();
                }
            });
        }

        public void bind(HeaderData data) {
            if (data != null) {
                // 绑定财务概览数据
                tvTodayExpense.setText(data.getTodayExpense() != null ? data.getTodayExpense() : "¥0.00");
                tvMonthExpense.setText(data.getMonthExpense() != null ? data.getMonthExpense() : "¥0.00");
                tvMonthIncome.setText(data.getMonthIncome() != null ? data.getMonthIncome() : "¥0.00");
                
                // 绑定预算数据
                budgetProgress.setProgress(data.getBudgetProgress());
                // 注意：在实际应用中，您可能需要根据预算状态选择不同的颜色
                budgetProgress.setIndicatorColor(data.getBudgetProgressColor());
                
                // 根据是否有预算显示不同的文本
                if (data.isHasBudget()) {
                    tvBudgetUsage.setText(data.getBudgetUsageText() != null ? data.getBudgetUsageText() : "¥0.00/¥0.00");
                } else {
                    tvBudgetUsage.setText("请先设置预算");
                }
            }
        }
    }

    // 空状态视图持有者
    class EmptyStateViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvMessage;

        public EmptyStateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_empty_title);
            tvMessage = itemView.findViewById(R.id.tv_empty_message);
        }

        public void bind(EmptyStateData data) {
            if (data != null) {
                tvTitle.setText(data.getTitle());
                tvMessage.setText(data.getMessage());
            }
        }
    }
}