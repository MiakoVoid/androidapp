package com.example.greenfinance.presentation.category.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Category;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_MAIN_CATEGORY = 0;
    private static final int TYPE_SUB_CATEGORY = 1;

    private List<Object> items = new ArrayList<>();
    private Set<Long> expandedCategories = new HashSet<>();
    private Category selectedMainCategory;
    private Category.SubCategory selectedSubCategory;
    private OnCategoryClickListener listener;

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_MAIN_CATEGORY) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_category, parent, false);
            return new MainCategoryViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_sub_category, parent, false);
            return new SubCategoryViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_MAIN_CATEGORY) {
            MainCategoryViewHolder mainHolder = (MainCategoryViewHolder) holder;
            Category category = (Category) items.get(position);
            mainHolder.bind(category);
        } else {
            SubCategoryViewHolder subHolder = (SubCategoryViewHolder) holder;
            Category.SubCategory subCategory = (Category.SubCategory) items.get(position);
            subHolder.bind(subCategory);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public int getItemViewType(int position) {
        Object item = items.get(position);
        return item instanceof Category ? TYPE_MAIN_CATEGORY : TYPE_SUB_CATEGORY;
    }

    public void setCategories(List<Category> categories) {
        this.items.clear();
        if (categories != null) {
            for (Category category : categories) {
                this.items.add(category);
                // 如果该分类是展开状态且有子分类，则添加子分类项
                if (expandedCategories.contains(category.getId()) && category.getSubCategories() != null) {
                    this.items.addAll(category.getSubCategories());
                }
            }
        }
        notifyDataSetChanged();
    }

    public void toggleCategoryExpansion(Category category) {
        long categoryId = category.getId();
        if (expandedCategories.contains(categoryId)) {
            // 收起子分类
            expandedCategories.remove(categoryId);
            
            // 移除该分类下的所有子分类项
            List<Object> itemsToRemove = new ArrayList<>();
            for (Object item : items) {
                if (item instanceof Category.SubCategory) {
                    Category.SubCategory subCategory = (Category.SubCategory) item;
                    if (subCategory.getCategoryId() == categoryId) {
                        itemsToRemove.add(item);
                    }
                }
            }
            items.removeAll(itemsToRemove);
            
            // 更新选中状态
            if (selectedMainCategory != null && selectedMainCategory.getId() == categoryId) {
                selectedSubCategory = null;
            }
        } else {
            // 展开子分类
            expandedCategories.add(categoryId);
            
            // 在主分类后插入子分类项
            int insertPosition = items.indexOf(category) + 1;
            if (category.getSubCategories() != null) {
                items.addAll(insertPosition, category.getSubCategories());
            }
        }
        notifyDataSetChanged();
    }

    public void setSelectedCategory(Category category) {
        this.selectedMainCategory = category;
        notifyDataSetChanged();
    }

    public void setSelectedSubCategory(Category.SubCategory subCategory) {
        this.selectedSubCategory = subCategory;
        notifyDataSetChanged();
    }

    public void clearSelection() {
        this.selectedMainCategory = null;
        this.selectedSubCategory = null;
        notifyDataSetChanged();
    }

    public List<Category> getCategories() {
        List<Category> categories = new ArrayList<>();
        for (Object item : items) {
            if (item instanceof Category) {
                categories.add((Category) item);
            }
        }
        return categories;
    }

    class MainCategoryViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategoryIcon;
        private TextView tvCategoryName;
        private ImageView ivSubIndicator;

        public MainCategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            ivSubIndicator = itemView.findViewById(R.id.iv_sub_indicator);
        }

        public void bind(Category category) {
            tvCategoryName.setText(category.getName());
            
            // 设置选中状态
            if (selectedMainCategory != null && selectedMainCategory.getId() == category.getId() && selectedSubCategory == null) {
                itemView.setBackgroundColor(itemView.getContext().getResources().getColor(R.color.selected_category_background));
            } else {
                itemView.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.transparent));
            }
            
            // 设置子分类指示器
            if (category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
                ivSubIndicator.setVisibility(View.VISIBLE);
                if (expandedCategories.contains(category.getId())) {
                    ivSubIndicator.setImageResource(R.drawable.ic_arrow_drop_up);
                } else {
                    ivSubIndicator.setImageResource(R.drawable.ic_arrow_drop_down);
                }
            } else {
                ivSubIndicator.setVisibility(View.GONE);
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMainCategoryClick(category);
                }
            });
        }
    }

    class SubCategoryViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategoryIcon;
        private TextView tvCategoryName;

        public SubCategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
        }

        public void bind(Category.SubCategory subCategory) {
            tvCategoryName.setText(subCategory.getName());
            
            // 设置选中状态
            if (selectedSubCategory != null && selectedSubCategory.getId() == subCategory.getId()) {
                itemView.setBackgroundColor(itemView.getContext().getResources().getColor(R.color.selected_category_background));
            } else {
                itemView.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.transparent));
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSubCategoryClick(subCategory);
                }
            });
        }
    }

    public interface OnCategoryClickListener {
        void onMainCategoryClick(Category category);
        void onSubCategoryClick(Category.SubCategory subCategory);
    }
}