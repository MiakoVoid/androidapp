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
            // 使用精确的范围更新代替 notifyDataSetChanged
            notifyItemRangeChanged(0, getItemCount());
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
        // 仅刷新账单项，避免刷新 header 和 empty state
        // 从位置 1 开始遍历所有账单项进行刷新
        for (int i = 1; i < items.size(); i++) {
            Object item = items.get(i);
            if (item instanceof Bill) {
                Bill bill = (Bill) item;
                if (bill.getId() == billId) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }
    }

    public List<Long> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    public void setHeaderData(HeaderData headerData) {
        List<Object> oldItems = new ArrayList<>(items);
        this.headerData = headerData;
        
        List<Object> newItemsList = new ArrayList<>(oldItems);
        if (newItemsList.isEmpty()) {
            newItemsList.add(headerData != null ? headerData : createDefaultHeaderData());
        } else {
            newItemsList.set(0, headerData != null ? headerData : createDefaultHeaderData());
        }
        dispatchDiff(oldItems, newItemsList);
    }

    public void setHasBills(boolean hasBills) {
        if (this.hasBills == hasBills) return;
        List<Object> oldItems = new ArrayList<>(items);
        this.hasBills = hasBills;
        
        // 由于 updateItemsList 逻辑比较复杂且直接操作 items，这里我们手动构建 newItemsList
        List<Object> newItemsList = new ArrayList<>();
        newItemsList.add(headerData != null ? headerData : createDefaultHeaderData());
        
        if (!hasBills) {
            newItemsList.add(new EmptyStateData("暂无账单", "请开始记账"));
        } else {
            // 如果 hasBills 为 true，但目前列表里除了 header 只有 empty state，
            // 那么在没有新数据进来前，我们先保持现状或清空非 header 部分
            // 实际开发中通常由 setBills/setItems 来填充真实数据
        }
        
        dispatchDiff(oldItems, newItemsList);
    }

    public void setItems(List<Object> groupedItems) {
        List<Object> oldItems = new ArrayList<>(items);
        List<Object> newItemsList = new ArrayList<>();
        newItemsList.add(headerData != null ? headerData : createDefaultHeaderData());
        if (groupedItems.isEmpty()) {
            newItemsList.add(new EmptyStateData("暂无账单", "请开始记账"));
        } else {
            newItemsList.addAll(groupedItems);
        }
        dispatchDiff(oldItems, newItemsList);
    }

    public void setBills(List<Bill> bills) {
        List<Object> oldItems = new ArrayList<>(items);
        // 使用工具类对账单进行分组
        List<Object> groupedItems = BillDateGroupUtil.groupBillsByDate(bills);
        
        List<Object> newItemsList = new ArrayList<>();
        newItemsList.add(headerData != null ? headerData : createDefaultHeaderData());
        if (groupedItems.isEmpty() && (bills == null || bills.isEmpty())) {
            // 如果没有账单数据，添加空状态视图
            newItemsList.add(new EmptyStateData("暂无账单", "请开始记账"));
        } else {
            newItemsList.addAll(groupedItems);
        }
        dispatchDiff(oldItems, newItemsList);
    }

    private HeaderData createDefaultHeaderData() {
        return new HeaderData("¥0.00", "¥0.00", "¥0.00", 0, 
                R.color.budget_sufficient, "", "请先设置预算", false);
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

    private final android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private volatile boolean isDispatching = false; // 防止并发执行Diff计算
    private final Object diffLock = new Object();

    private void dispatchDiff(List<Object> oldItems, List<Object> newItems) {
        synchronized (diffLock) {
            if (isDispatching) {
                // 如果已经有Diff计算在执行，直接更新数据并通知，避免并发问题
                mainHandler.post(() -> {
                    items.clear();
                    items.addAll(newItems);
                    notifyDataSetChanged(); // 使用全局通知避免数据不一致
                });
                return;
            }
            isDispatching = true;
        }
        
        mainHandler.post(() -> {
            try {
                // 在主线程中同步执行 DiffUtil 计算，避免并发问题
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
                            return true;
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
                
                // 先更新 items 数据，再应用 DiffUtil 的更新通知
                items.clear();
                items.addAll(newItems);
                diffResult.dispatchUpdatesTo(this);
            } finally {
                synchronized (diffLock) {
                    isDispatching = false;
                }
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        // 增加边界检查，防止越界访问
        if (position < 0 || position >= items.size()) {
            return TYPE_EMPTY;
        }
        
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
        // 增加边界检查，防止越界访问
        if (position < 0 || position >= items.size()) {
            return;
        }
        
        Object item = items.get(position);
        
        if (holder instanceof HeaderViewHolder) {
            if (item instanceof HeaderData) {
                ((HeaderViewHolder) holder).bind((HeaderData) item);
            }
        } else if (holder instanceof BillAdapter.HeaderViewHolder) {
            if (item instanceof BillHeader) {
                ((BillAdapter.HeaderViewHolder) holder).bind((BillHeader) item);
            }
        } else if (holder instanceof EmptyStateViewHolder) {
            if (item instanceof EmptyStateData) {
                ((EmptyStateViewHolder) holder).bind((EmptyStateData) item);
            }
        } else if (holder instanceof BillAdapter.BillViewHolder) {
            if (item instanceof Bill) {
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
        private String budgetUsageText; // 本月使用/总额
        private String dailyBudgetText; // 每日预算/本日剩余
        private boolean hasBudget; // 是否设置了预算

        public HeaderData(String todayExpense, String monthExpense, String monthIncome, int budgetProgress, int budgetProgressColor, String budgetUsageText, String dailyBudgetText, boolean hasBudget) {
            this.todayExpense = todayExpense;
            this.monthExpense = monthExpense;
            this.monthIncome = monthIncome;
            this.budgetProgress = budgetProgress;
            this.budgetProgressColor = budgetProgressColor;
            this.budgetUsageText = budgetUsageText;
            this.dailyBudgetText = dailyBudgetText;
            this.hasBudget = hasBudget;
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
                    java.util.Objects.equals(budgetUsageText, that.budgetUsageText) &&
                    java.util.Objects.equals(dailyBudgetText, that.dailyBudgetText);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(todayExpense, monthExpense, monthIncome, budgetProgress, budgetProgressColor, budgetUsageText, dailyBudgetText, hasBudget);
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

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            EmptyStateData that = (EmptyStateData) o;
            return java.util.Objects.equals(title, that.title) &&
                    java.util.Objects.equals(message, that.message);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(title, message);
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
        private TextView tvDailyBudget;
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
            tvDailyBudget = itemView.findViewById(R.id.tv_daily_budget);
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
                // 绑定财务概览数据 - 使用 setTextIfChanged 逻辑减少重绘
                setTextIfChanged(tvTodayExpense, data.getTodayExpense() != null ? data.getTodayExpense() : "¥0.00");
                setTextIfChanged(tvMonthExpense, data.getMonthExpense() != null ? data.getMonthExpense() : "¥0.00");
                setTextIfChanged(tvMonthIncome, data.getMonthIncome() != null ? data.getMonthIncome() : "¥0.00");
                
                // 绑定预算数据 - 仅在变化时更新进度，避免无效动画
                int newProgress = data.getBudgetProgress();
                // 进度条最大值为100
                int displayProgress = Math.min(newProgress, 100);
                if (budgetProgress.getProgress() != displayProgress) {
                    budgetProgress.setProgress(displayProgress);
                }
                
                int newColor = data.getBudgetProgressColor();
                // 只有颜色资源变化时才更新，防止频繁设置
                if (budgetProgress.getIndicatorColor() == null || budgetProgress.getIndicatorColor()[0] != itemView.getContext().getColor(newColor)) {
                    budgetProgress.setIndicatorColor(itemView.getContext().getColor(newColor));
                }
                
                // 根据是否有预算显示不同的文本
                if (data.isHasBudget()) {
                    setTextIfChanged(tvDailyBudget, data.getDailyBudgetText() != null ? data.getDailyBudgetText() : "今日预算：¥0.00");
                    setTextIfChanged(tvBudgetUsage, data.getBudgetUsageText() != null ? data.getBudgetUsageText() : "¥0.00 / ¥0.00");
                    tvDailyBudget.setVisibility(View.VISIBLE);
                    tvBudgetUsage.setVisibility(View.VISIBLE);
                    budgetProgress.setVisibility(View.VISIBLE);
                } else {
                    setTextIfChanged(tvDailyBudget, "请先设置预算以管理财务");
                    tvBudgetUsage.setVisibility(View.GONE);
                    budgetProgress.setVisibility(View.GONE);
                    tvDailyBudget.setVisibility(View.VISIBLE);
                }
            }
        }

        private void setTextIfChanged(TextView view, String text) {
            if (view == null || text == null) return;
            if (!view.getText().toString().equals(text)) {
                view.setText(text);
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