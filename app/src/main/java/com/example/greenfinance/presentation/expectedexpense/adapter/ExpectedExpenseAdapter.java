package com.example.greenfinance.presentation.expectedexpense.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.databinding.ItemExpectedExpenseBinding;
import com.example.greenfinance.presentation.bill.adapter.BillAdapter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExpectedExpenseAdapter extends RecyclerView.Adapter<ExpectedExpenseAdapter.VH> {
    private final List<ExpectedExpense> items = new ArrayList<>();
    private final OnItemClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MM月dd日 HH:mm", Locale.CHINA);

    public interface OnItemClickListener {
        void onItemClick(ExpectedExpense item);
        void onConfirmClick(ExpectedExpense item);
        void onDeleteClick(ExpectedExpense item);
    }

    public ExpectedExpenseAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<ExpectedExpense> newList) {
        if (newList == null) {
            newList = new ArrayList<>();
        }
        final List<ExpectedExpense> finalNewList = newList;
        DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() { return items.size(); }
            @Override
            public int getNewListSize() { return finalNewList.size(); }
            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return items.get(oldItemPosition).getId() == finalNewList.get(newItemPosition).getId();
            }
            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                return items.get(oldItemPosition).equals(finalNewList.get(newItemPosition));
            }
        });
        items.clear();
        items.addAll(finalNewList);
        result.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExpectedExpenseBinding binding = ItemExpectedExpenseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    class VH extends RecyclerView.ViewHolder {
        private final ItemExpectedExpenseBinding binding;

        VH(ItemExpectedExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ExpectedExpense item) {
            binding.setExpectedExpense(item);
            binding.tvCategory.setText(item.getCategoryName());
            binding.tvAmount.setText(BillAdapter.formatMoneyWithSymbol(item.getAmount()));
            // 日期格式化: 仅展示 月-日
            if (item.getDueDate() != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MM-dd", java.util.Locale.getDefault());
                binding.tvTime.setText(sdf.format(item.getDueDate()));
            } else {
                binding.tvTime.setText("");
            }

            // 备注换行显示
            if (item.getRemark() != null && !item.getRemark().isEmpty()) {
                binding.tvRemark.setText(item.getRemark());
                binding.tvRemark.setVisibility(View.VISIBLE);
            } else {
                binding.tvRemark.setVisibility(View.GONE);
            }

            IconUtils.loadIcon(itemView.getContext(), binding.ivCategoryIcon, item.getCategoryIcon());

            // Status
            boolean isPaid = item.isPaid();
            binding.ivStatusIcon.setImageResource(isPaid ? R.drawable.ic_check : R.drawable.ic_status_dot);
            int statusColor = itemView.getContext().getColor(isPaid ? R.color.payment_status_paid : R.color.payment_status_unpaid);
            binding.ivStatusIcon.setColorFilter(statusColor);
            binding.tvStatusText.setText(isPaid ? "已支付" : "待支付");
            binding.tvStatusText.setTextColor(statusColor);

            binding.btnConfirm.setVisibility(isPaid ? View.GONE : View.VISIBLE);
            
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(item);
            });
            binding.btnConfirm.setOnClickListener(v -> {
                if (listener != null) listener.onConfirmClick(item);
            });
            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(item);
            });
            
            binding.executePendingBindings();
        }
    }
}
