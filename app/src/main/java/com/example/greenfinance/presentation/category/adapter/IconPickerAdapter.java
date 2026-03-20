package com.example.greenfinance.presentation.category.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;

import java.util.List;

/**
 * 图标选择适配器
 */
public class IconPickerAdapter extends RecyclerView.Adapter<IconPickerAdapter.ViewHolder> {

    private final List<String> icons;
    private final OnIconSelectedListener listener;

    public interface OnIconSelectedListener {
        void onIconSelected(String iconIdentifier, int position);
    }

    public IconPickerAdapter(List<String> icons, OnIconSelectedListener listener) {
        this.icons = icons;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_icon_picker, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(icons.get(position), position);
    }

    @Override
    public int getItemCount() {
        return icons != null ? icons.size() : 0;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_icon);
        }

        public void bind(String iconIdentifier, int position) {
            IconUtils.loadIcon(itemView.getContext(), ivIcon, iconIdentifier);
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onIconSelected(iconIdentifier, position);
                }
            });
        }
    }
}
