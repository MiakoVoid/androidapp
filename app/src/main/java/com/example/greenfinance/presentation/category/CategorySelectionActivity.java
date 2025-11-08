package com.example.greenfinance.presentation.category;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.presentation.category.adapter.CategoryAdapter;
import com.example.greenfinance.presentation.category.viewmodel.CategorySelectionViewModel;
import com.google.android.material.tabs.TabLayout;

import lombok.Getter;

/**
 * 分类选择界面
 * 支持主分类和子分类的选择
 */
public class CategorySelectionActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener {

    private CategorySelectionViewModel viewModel;
    private CategoryAdapter categoryAdapter;
    private RecyclerView categoryRecyclerView;
    private Button confirmButton;
    private TabLayout typeTabLayout;

    // Getter方法供ViewModel使用
    // 选中的主分类
    @Getter
    private Category selectedMainCategory;
    // 选中的子分类
    @Getter
    private Category.SubCategory selectedSubCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_selection);

        // 初始化ViewModel
        viewModel = new ViewModelProvider(this).get(CategorySelectionViewModel.class);

        // 初始化视图
        initViews();

        // 设置观察者
        setupObservers();

        // 设置默认类型为支出
        viewModel.setType(1); // 1表示支出
    }

    private void initViews() {
        // 初始化TabLayout
        typeTabLayout = findViewById(R.id.tab_category_type);
        typeTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // 切换类型：1-支出，2-收入
                int type = tab.getPosition() + 1;
                viewModel.setType(type);
                clearSelection(); // 清除之前的选择
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        // 分类RecyclerView（包含主分类和子分类）
        categoryRecyclerView = findViewById(R.id.rv_main_categories);
        categoryRecyclerView.setLayoutManager(new GridLayoutManager(this, 4));
        categoryAdapter = new CategoryAdapter(this);
        categoryRecyclerView.setAdapter(categoryAdapter);

        // 确认按钮
        confirmButton = findViewById(R.id.btn_confirm);
        confirmButton.setOnClickListener(v -> {
            // 返回选中的分类结果
            finishWithResult();
        });

        // 返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // 隐藏原来的子分类容器
        View subCategoryContainer = findViewById(R.id.sub_category_container);
        subCategoryContainer.setVisibility(View.GONE);
    }

    private void setupObservers() {
        // 观察主分类数据
        viewModel.getMainCategories().observe(this, categories -> {
            if (categories != null) {
                categoryAdapter.setCategories(categories);
            }
        });
    }

    @Override
    public void onMainCategoryClick(Category category) {
        // 检查是否有子分类
        if (category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
            // 有子分类，切换展开状态
            categoryAdapter.toggleCategoryExpansion(category);
        } else {
            // 没有子分类，直接选中主分类
            selectMainCategory(category);
        }
    }

    @Override
    public void onSubCategoryClick(Category.SubCategory subCategory) {
        // 查找对应的主分类
        if (categoryAdapter.getCategories() != null) {
            for (Category category : categoryAdapter.getCategories()) {
                if (category.getId() == subCategory.getCategoryId()) {
                    selectedMainCategory = category;
                    categoryAdapter.setSelectedCategory(category);
                    break;
                }
            }
        }

        // 更新选中的子分类
        selectedSubCategory = subCategory;
        categoryAdapter.setSelectedSubCategory(subCategory);

        // 更新确认按钮状态
        updateConfirmButtonState();
    }

    /**
     * 选中主分类
     * @param category 主分类
     */
    private void selectMainCategory(Category category) {
        // 更新选中的主分类
        selectedMainCategory = category;
        selectedSubCategory = null;

        // 更新适配器的选中状态
        categoryAdapter.setSelectedCategory(category);
        categoryAdapter.setSelectedSubCategory(null);

        // 更新确认按钮状态
        updateConfirmButtonState();
    }

    private void updateConfirmButtonState() {
        // 如果选中了主分类（无论是否有子分类），启用确认按钮
        confirmButton.setEnabled(selectedMainCategory != null);
    }

    private void clearSelection() {
        selectedMainCategory = null;
        selectedSubCategory = null;
        categoryAdapter.clearSelection();
        updateConfirmButtonState();
    }

    private void finishWithResult() {
        Intent resultIntent = new Intent();

        // 将选中的主分类信息放入结果中
        if (selectedMainCategory != null) {
            resultIntent.putExtra("selected_main_category_id", selectedMainCategory.getId());
            resultIntent.putExtra("selected_main_category_name", selectedMainCategory.getName());
        }

        // 将选中的子分类信息放入结果中
        if (selectedSubCategory != null) {
            resultIntent.putExtra("selected_sub_category_id", selectedSubCategory.getId());
            resultIntent.putExtra("selected_sub_category_name", selectedSubCategory.getName());
            resultIntent.putExtra("selected_sub_category_parent_id", selectedSubCategory.getCategoryId());
        }

        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}