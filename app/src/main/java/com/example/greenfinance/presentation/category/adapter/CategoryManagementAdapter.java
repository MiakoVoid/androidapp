package com.example.greenfinance.presentation.category.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryManagementAdapter extends RecyclerView.Adapter<CategoryManagementAdapter.ViewHolder> {

    private List<Category> categories = new ArrayList<>();
    private OnCategoryActionListener listener;
    private Long expandedCategoryId = null;

    public CategoryManagementAdapter(OnCategoryActionListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    public List<Category> getCategories() {
        return categories;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_management, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(categories.get(position));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName;
        ImageView ivDragHandle;
        RecyclerView rvSubCategories;
        ImageView ivDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_category_icon);
            tvName = itemView.findViewById(R.id.tv_category_name);
            ivDragHandle = itemView.findViewById(R.id.iv_drag_handle);
            rvSubCategories = itemView.findViewById(R.id.rv_sub_categories);
            ivDelete = itemView.findViewById(R.id.iv_delete);
        }

        public void bind(Category category) {
            tvName.setText(category.getName());
            IconUtils.loadIcon(itemView.getContext(), ivIcon, category.getCategoryIcon());

            // Handle expansion
            boolean isExpanded = expandedCategoryId != null && expandedCategoryId == category.getId();
            rvSubCategories.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                if (isExpanded) {
                    expandedCategoryId = null;
                } else {
                    expandedCategoryId = category.getId();
                }
                notifyDataSetChanged();
            });
            
            ivDragHandle.setOnClickListener(v -> {
                if (listener != null) listener.onEditCategory(category);
            });

            // Sub-categories
            if (isExpanded && category.getSubCategories() != null) {
                SubCategoryAdapter subAdapter = new SubCategoryAdapter(category.getSubCategories(), category.getCategoryIcon(), listener);
                rvSubCategories.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
                rvSubCategories.setAdapter(subAdapter);
            }
        }
    }

    private static class SubCategoryAdapter extends RecyclerView.Adapter<SubCategoryAdapter.SubViewHolder> {
        private List<Category.SubCategory> subCategories;
        private String parentIcon;
        private OnCategoryActionListener listener;

        public SubCategoryAdapter(List<Category.SubCategory> subCategories, String parentIcon, OnCategoryActionListener listener) {
            this.subCategories = subCategories;
            this.parentIcon = parentIcon;
            this.listener = listener;
        }

        @NonNull
        @Override
        public SubViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // Re-use the same layout or a simplified one. 
            // For imitation, sub-categories in Mgmt usually look similar but indented.
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_category_management, parent, false);
            return new SubViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull SubViewHolder holder, int position) {
            Category.SubCategory sub = subCategories.get(position);
            holder.tvName.setText(sub.getName());
            
            // 如果子分类没有图标，则尝试使用父分类的图标作为回退
            IconUtils.loadIcon(holder.itemView.getContext(), holder.ivIcon, sub.getCategoryIcon(), 
                    IconUtils.getDrawableResourceId(holder.itemView.getContext(), parentIcon));
            
            // Indent sub-items
            holder.itemView.setPadding(32, 0, 0, 0); 
            holder.ivDragHandle.setVisibility(View.GONE); // Maybe edit instead?
            
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onEditSubCategory(sub);
            });
        }

        @Override
        public int getItemCount() {
            return subCategories != null ? subCategories.size() : 0;
        }

        class SubViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvName;
            ImageView ivDragHandle;

            public SubViewHolder(@NonNull View itemView) {
                super(itemView);
                ivIcon = itemView.findViewById(R.id.iv_category_icon);
                tvName = itemView.findViewById(R.id.tv_category_name);
                ivDragHandle = itemView.findViewById(R.id.iv_drag_handle);
                // Hide unused views
                itemView.findViewById(R.id.rv_sub_categories).setVisibility(View.GONE);
            }
        }
    }

    public interface OnCategoryActionListener {
        void onEditCategory(Category category);
        void onEditSubCategory(Category.SubCategory subCategory);
    }
}
