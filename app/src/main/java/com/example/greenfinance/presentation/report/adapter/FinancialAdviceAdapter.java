package com.example.greenfinance.presentation.report.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;

import java.util.ArrayList;
import java.util.List;

public class FinancialAdviceAdapter extends RecyclerView.Adapter<FinancialAdviceAdapter.ViewHolder> {

    private final List<String> advices = new ArrayList<>();

    public void setAdvices(String content) {
        advices.clear();
        if (content != null && !content.isEmpty()) {
            // 处理后端返回的多行文本或带数字列表的文本
            // 支持多种换行符格式 (\\n, \\r\\n, 或直接换行)
            String[] lines = content.split("\\r?\\n|\\\\n");
            for (String line : lines) {
                String trimmed = line.trim();
                // 过滤掉空白行和分隔符行
                if (trimmed.isEmpty() || trimmed.equals("---")) continue;
                advices.add(trimmed);
            }
        }
        android.util.Log.d("FinancialAdviceAdapter", "setAdvices: advices size=" + advices.size());
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_financial_advice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvContent.setText(advices.get(position));
    }

    @Override
    public int getItemCount() {
        return advices.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvContent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tv_advice_content);
        }
    }
}
