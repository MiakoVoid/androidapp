package com.example.greenfinance.presentation.bill.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryRepositoryImpl;
import com.example.greenfinance.common.util.CategorySelectionLogic;
import com.example.greenfinance.presentation.category.adapter.CategoryAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

public class CategoryPickerBottomSheet extends BottomSheetDialogFragment implements CategoryAdapter.OnCategoryClickListener {
    private static final String ARG_TYPE = "type";
    private static final String ARG_SELECTED_CATEGORY_ID = "selected_category_id";
    private static final String ARG_SELECTED_SUB_CATEGORY_ID = "selected_sub_category_id";

    public interface OnCategorySelectedListener {
        void onCategorySelected(Category mainCategory, @Nullable Category.SubCategory subCategory);
    }

    private OnCategorySelectedListener listener;
    private CategoryRepositoryImpl categoryRepository;
    private CategoryAdapter adapter;
    private List<Category> categories = new ArrayList<>();
    private final CategorySelectionLogic selectionLogic = new CategorySelectionLogic();

    private BillType type;
    private Long selectedCategoryId;
    private Long selectedSubCategoryId;

    public static CategoryPickerBottomSheet newInstance(BillType type, @Nullable Long selectedCategoryId, @Nullable Long selectedSubCategoryId) {
        CategoryPickerBottomSheet sheet = new CategoryPickerBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_TYPE, type.getValue());
        if (selectedCategoryId != null) {
            args.putLong(ARG_SELECTED_CATEGORY_ID, selectedCategoryId);
        }
        if (selectedSubCategoryId != null) {
            args.putLong(ARG_SELECTED_SUB_CATEGORY_ID, selectedSubCategoryId);
        }
        sheet.setArguments(args);
        return sheet;
    }

    public void setOnCategorySelectedListener(OnCategorySelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_category_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // 设置 BottomSheet 背景色为淡灰绿色
        View bottomSheet = view.findViewById(android.R.id.content);
        if (bottomSheet != null) {
            bottomSheet.setBackgroundColor(getResources().getColor(R.color.light_grey_green, null));
        }
        
        Bundle args = getArguments();
        int typeValue = args != null ? args.getInt(ARG_TYPE, 1) : 1;
        type = BillType.fromInt(typeValue);
        selectedCategoryId = args != null && args.containsKey(ARG_SELECTED_CATEGORY_ID) ? args.getLong(ARG_SELECTED_CATEGORY_ID) : null;
        selectedSubCategoryId = args != null && args.containsKey(ARG_SELECTED_SUB_CATEGORY_ID) ? args.getLong(ARG_SELECTED_SUB_CATEGORY_ID) : null;

        categoryRepository = CategoryRepositoryImpl.getInstance(requireContext());
        RecyclerView recyclerView = view.findViewById(R.id.rv_categories);
        adapter = new CategoryAdapter(this);
        adapter.setSpanCount(6);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 6));
        recyclerView.setAdapter(adapter);

        categoryRepository.getCategories(type.getValue()).observe(getViewLifecycleOwner(), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                categories = response.getData();
                adapter.setCategories(categories);
                applySelection(categories);
            } else {
                categories = new ArrayList<>();
                adapter.setCategories(new ArrayList<>());
            }
        });
    }

    private void applySelection(List<Category> categories) {
        if (categories == null || categories.isEmpty() || selectedCategoryId == null) {
            return;
        }
        for (Category category : categories) {
            if (category != null && category.getId() == selectedCategoryId) {
                adapter.setSelectedCategory(category);
                if (selectedSubCategoryId != null && category.getSubCategories() != null) {
                    for (Category.SubCategory sub : category.getSubCategories()) {
                        if (sub != null && sub.getId() == selectedSubCategoryId) {
                            adapter.setSelectedSubCategory(sub);
                            break;
                        }
                    }
                }
                break;
            }
        }
    }

    @Override
    public void onMainCategoryClick(Category category) {
        if (category == null) {
            return;
        }

        boolean hasSub = category.getSubCategories() != null && !category.getSubCategories().isEmpty();
        if (hasSub) {
            int action = selectionLogic.onMainCategoryClicked(category.getId(), true);
            if (action == CategorySelectionLogic.ACTION_SELECT_MAIN) {
                notifySelected(category, null);
                dismissAllowingStateLoss();
                return;
            }
            adapter.toggleCategoryExpansion(category);
            adapter.setSelectedCategory(category);
            adapter.setSelectedSubCategory(null);
            return;
        }

        selectionLogic.onMainCategoryClicked(category.getId(), false);
        notifySelected(category, null);
        dismissAllowingStateLoss();
    }

    @Override
    public void onSubCategoryClick(Category.SubCategory subCategory) {
        if (subCategory == null) {
            return;
        }
        Category main = null;
        if (categories != null) {
            for (Category category : categories) {
                if (category != null && category.getId() == subCategory.getCategoryId()) {
                    main = category;
                    break;
                }
            }
        }
        if (main != null) {
            notifySelected(main, subCategory);
            dismissAllowingStateLoss();
        }
    }

    private void notifySelected(Category mainCategory, @Nullable Category.SubCategory subCategory) {
        if (listener != null) {
            listener.onCategorySelected(mainCategory, subCategory);
        }
    }
}
