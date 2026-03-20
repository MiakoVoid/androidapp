package com.example.greenfinance.presentation.category.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class SubCategoryAdapter extends RecyclerView.Adapter<SubCategoryAdapter.SubCategoryViewHolder> {

    private List<Category.SubCategory> subCategories = new ArrayList<>();
    private Category.SubCategory selectedSubCategory;
    private OnSubCategoryClickListener listener;

    public interface OnSubCategoryClickListener {
        void onSubCategoryClick(Category.SubCategory subCategory);
    }

    public SubCategoryAdapter(OnSubCategoryClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public SubCategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false); // Reuse item_category layout or create a new one
        return new SubCategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubCategoryViewHolder holder, int position) {
        Category.SubCategory subCategory = subCategories.get(position);
        holder.bind(subCategory);
    }

    @Override
    public int getItemCount() {
        return subCategories.size();
    }

    public void setSubCategories(List<Category.SubCategory> subCategories) {
        this.subCategories.clear();
        if (subCategories != null) {
            this.subCategories.addAll(subCategories);
        }
        notifyDataSetChanged();
    }

    public void setSelectedSubCategory(Category.SubCategory subCategory) {
        this.selectedSubCategory = subCategory;
        notifyDataSetChanged();
    }
    
    public void clearSelection() {
        this.selectedSubCategory = null;
        notifyDataSetChanged();
    }

    class SubCategoryViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategoryIcon;
        private TextView tvCategoryName;

        public SubCategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            
            // Hide sub-indicator if reused layout has it
            View subIndicator = itemView.findViewById(R.id.iv_sub_indicator);
            if (subIndicator != null) {
                subIndicator.setVisibility(View.GONE);
            }
        }

        public void bind(Category.SubCategory subCategory) {
            tvCategoryName.setText(subCategory.getName());

            // Set icon using IconUtils
            IconUtils.loadIcon(itemView.getContext(), ivCategoryIcon, subCategory.getCategoryIcon());

            // Set selection state
            Context context = itemView.getContext();
            if (selectedSubCategory != null && selectedSubCategory.getId() == subCategory.getId()) {
                itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.selected_category_background));
            } else {
                itemView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSubCategoryClick(subCategory);
                }
            });
        }
    }
}
