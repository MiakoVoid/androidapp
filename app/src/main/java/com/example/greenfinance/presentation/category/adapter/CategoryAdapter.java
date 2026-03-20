package com.example.greenfinance.presentation.category.adapter;

import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int TYPE_CATEGORY = 0;
    public static final int TYPE_SUB_PANEL = 1;
    
    private int currentSpanCount = 5;

    private List<Object> displayList = new ArrayList<>();
    private List<Category> originalCategories = new ArrayList<>();
    
    private Long expandedCategoryId = null;
    private Category selectedMainCategory;
    private Category.SubCategory selectedSubCategory;
    private OnCategoryClickListener listener;
    private RecyclerView recyclerView;

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.recyclerView = recyclerView;
        updateSpanSizeLookup();
    }
    
    public void setSpanCount(int spanCount) {
        this.currentSpanCount = spanCount;
        updateSpanSizeLookup();
    }
    
    private void updateSpanSizeLookup() {
        if (recyclerView != null && recyclerView.getLayoutManager() instanceof GridLayoutManager) {
            GridLayoutManager layoutManager = (GridLayoutManager) recyclerView.getLayoutManager();
            layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
                @Override
                public int getSpanSize(int position) {
                    if (getItemViewType(position) == TYPE_SUB_PANEL) {
                        return currentSpanCount;
                    }
                    return 1;
                }
            });
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (displayList.get(position) instanceof Category) {
            return TYPE_CATEGORY;
        } else {
            return TYPE_SUB_PANEL;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_CATEGORY) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_category, parent, false);
            return new MainCategoryViewHolder(view);
        } else {
            // Create a container for sub categories
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_sub_category_panel, parent, false);
            return new SubCategoryPanelViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof MainCategoryViewHolder) {
            ((MainCategoryViewHolder) holder).bind((Category) displayList.get(position));
        } else if (holder instanceof SubCategoryPanelViewHolder) {
            ((SubCategoryPanelViewHolder) holder).bind((SubCategoryPanel) displayList.get(position));
        }
    }

    public Object getItemAt(int position) {
        if (position >= 0 && position < displayList.size()) {
            return displayList.get(position);
        }
        return null;
    }

    @Override
    public int getItemCount() {
        return displayList.size();
    }

    public void setCategories(List<Category> categories) {
        this.originalCategories = categories != null ? categories : new ArrayList<>();
        rebuildDisplayList();
    }

    private void rebuildDisplayList() {
        displayList.clear();
        if (originalCategories != null) {
            displayList.addAll(originalCategories);
            
            // Re-insert expanded panel if valid
            if (expandedCategoryId != null) {
                int index = -1;
                Category expandedCat = null;
                for (int i = 0; i < displayList.size(); i++) {
                    if (displayList.get(i) instanceof Category && ((Category) displayList.get(i)).getId() == expandedCategoryId) {
                        index = i;
                        expandedCat = (Category) displayList.get(i);
                        break;
                    }
                }
                
                if (index != -1 && expandedCat != null) {
                    insertPanelAfterRow(index, expandedCat);
                } else {
                    expandedCategoryId = null; // Reset if not found
                }
            }
        }
        safeNotifyDataSetChanged();
    }

    public void toggleCategoryExpansion(Category category) {
        if (category == null) return;
        
        // Requirement: Only displace/expand if there are sub-categories
        boolean hasSubCategories = category.getSubCategories() != null && !category.getSubCategories().isEmpty();
        
        long categoryId = category.getId();
        int clickedIndex = displayList.indexOf(category);
        
        if (clickedIndex == -1) return;

        boolean isExpandingSameOne = expandedCategoryId != null && expandedCategoryId == categoryId;

        // 1. Always remove existing panel if it's not the same one being toggled
        // OR if the clicked one has no subcategories (collapse current)
        int existingPanelIndex = -1;
        for (int i = 0; i < displayList.size(); i++) {
            if (displayList.get(i) instanceof SubCategoryPanel) {
                existingPanelIndex = i;
                break;
            }
        }

        if (existingPanelIndex != -1) {
            displayList.remove(existingPanelIndex);
            safeNotifyItemRemoved(existingPanelIndex);
            if (existingPanelIndex < clickedIndex) {
                clickedIndex--;
            }
        }

        if (isExpandingSameOne || !hasSubCategories) {
            expandedCategoryId = null;
        } else {
            expandedCategoryId = categoryId;
            // Accordion logic: find the end of the current row to insert the panel
            int row = clickedIndex / currentSpanCount;
            int insertIndex = (row + 1) * currentSpanCount;
            if (insertIndex > displayList.size()) {
                insertIndex = displayList.size();
            }
            
            displayList.add(insertIndex, new SubCategoryPanel(category));
            safeNotifyItemInserted(insertIndex);
            
            if (recyclerView != null) {
                recyclerView.smoothScrollToPosition(insertIndex);
            }
        }
        
        safeNotifyItemChanged(clickedIndex);
    }
    
    private void insertPanelAfterRow(int index, Category expandedCat) {
        int row = index / currentSpanCount;
        int insertIndex = (row + 1) * currentSpanCount;
        if (insertIndex > displayList.size()) insertIndex = displayList.size();
        displayList.add(insertIndex, new SubCategoryPanel(expandedCat));
    }

    public void setSelectedCategory(Category category) {
        this.selectedMainCategory = category;
        safeNotifyDataSetChanged();
    }

    public void setSelectedSubCategory(Category.SubCategory subCategory) {
        this.selectedSubCategory = subCategory;
        safeNotifyDataSetChanged();
    }

    public void clearSelection() {
        this.selectedMainCategory = null;
        this.selectedSubCategory = null;
        safeNotifyDataSetChanged();
    }

    public void collapseAll() {
        this.expandedCategoryId = null;
        rebuildDisplayList();
    }

    private void safeNotifyDataSetChanged() {
        try {
            notifyDataSetChanged();
        } catch (RuntimeException ignored) {
        }
    }

    private void safeNotifyItemRemoved(int position) {
        try {
            notifyItemRemoved(position);
        } catch (RuntimeException ignored) {
        }
    }

    private void safeNotifyItemInserted(int position) {
        try {
            notifyItemInserted(position);
        } catch (RuntimeException ignored) {
        }
    }

    private void safeNotifyItemChanged(int position) {
        try {
            notifyItemChanged(position);
        } catch (RuntimeException ignored) {
        }
    }

    // Wrapper for panel
    private static class SubCategoryPanel {
        Category category;
        SubCategoryPanel(Category category) { this.category = category; }
    }

    // ViewHolders
    class MainCategoryViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategoryIcon;
        private TextView tvCategoryName;
        private ImageView ivSubIndicator;

        public MainCategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            ivSubIndicator = itemView.findViewById(R.id.iv_sub_indicator);
            // Hide internal scrollview from old layout if present
            View scrollView = itemView.findViewById(R.id.sub_category_container_panel);
            if (scrollView != null) scrollView.setVisibility(View.GONE);
        }

        public void bind(Category category) {
            tvCategoryName.setText(category.getName());
            IconUtils.loadIcon(itemView.getContext(), ivCategoryIcon, category.getCategoryIcon());

            // Highlight
            boolean isSelected = selectedMainCategory != null && selectedMainCategory.getId() == category.getId();
            // Highlight if selected OR if subcategory of this is selected
            if (isSelected) {
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.selected_category_background));
            } else {
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.transparent));
            }

            // Indicator
            if (category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
                ivSubIndicator.setVisibility(View.VISIBLE);
                if (expandedCategoryId != null && expandedCategoryId == category.getId()) {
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

    class SubCategoryPanelViewHolder extends RecyclerView.ViewHolder {
        private ViewGroup container;

        public SubCategoryPanelViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.sub_category_container_panel);
            // In Grid mode, no need for Flexbox basis percent
        }

        public void bind(SubCategoryPanel panel) {
            container.removeAllViews();
            
            // Add animation
            AutoTransition transition = new AutoTransition();
            transition.setDuration(200);
            TransitionManager.beginDelayedTransition(container, transition);

            if (panel.category.getSubCategories() != null) {
                for (Category.SubCategory sub : panel.category.getSubCategories()) {
                    View subView = LayoutInflater.from(itemView.getContext())
                            .inflate(R.layout.item_sub_category, container, false);
                    
                    ImageView icon = subView.findViewById(R.id.iv_category_icon);
                    TextView name = subView.findViewById(R.id.tv_category_name);
                    
                    name.setText(sub.getName());
                    IconUtils.loadIcon(itemView.getContext(), icon, sub.getCategoryIcon());
                    
                    if (selectedSubCategory != null && selectedSubCategory.getId() == sub.getId()) {
                        subView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.selected_category_background));
                    } else {
                        subView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.transparent));
                    }
                    
                    subView.setOnClickListener(v -> {
                        if (listener != null) listener.onSubCategoryClick(sub);
                    });
                    
                    container.addView(subView);
                }
            }
        }
    }

    public interface OnCategoryClickListener {
        void onMainCategoryClick(Category category);
        void onSubCategoryClick(Category.SubCategory subCategory);
    }
}
