package com.example.greenfinance.presentation.category;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.presentation.category.adapter.CategoryManagementAdapter;
import com.example.greenfinance.presentation.category.adapter.IconPickerAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import com.example.greenfinance.presentation.category.viewmodel.CategorySelectionViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类管理界面
 * 支持主分类和子分类的增删改查
 */
public class CategoryManagementActivity extends AppCompatActivity implements CategoryManagementAdapter.OnCategoryActionListener {

    private CategorySelectionViewModel viewModel;
    private CategoryManagementAdapter categoryAdapter;
    private RecyclerView categoryRecyclerView;
    private FloatingActionButton fabAdd;
    private List<String> iconLibrary = new ArrayList<>();

    private ImageButton btnBack;
    private TabLayout typeTabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_management);

        // 初始化ViewModel
        viewModel = new ViewModelProvider(this).get(CategorySelectionViewModel.class);

        // 初始化视图
        initViews();

        // 设置观察者
        setupObservers();

        // 设置默认类型为支出
        viewModel.setType(1); // 1表示支出
        btnBack=findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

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
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // 主分类RecyclerView - 使用LinearLayoutManager实现树形垂直列表
        categoryRecyclerView = findViewById(R.id.rv_main_categories);
        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryManagementAdapter(this);
        categoryRecyclerView.setAdapter(categoryAdapter);

        // 添加按钮
        fabAdd = findViewById(R.id.fab_add);
        fabAdd.setOnClickListener(v -> showAddCategoryDialog());

        // 返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("分类管理");
        }


    }

    private void setupObservers() {
        // 观察主分类数据
        viewModel.getMainCategories().observe(this, categories -> {
            if (categories != null) {
                categoryAdapter.setCategories(categories);
            }
        });

        // 获取图标库
        viewModel.getIconLibrary().observe(this, response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                iconLibrary = response.getData();
                // 预加载图标资源 ID 到缓存，提升选择器打开速度
                IconUtils.preloadResources(this, iconLibrary);
            } else {
                // 如果获取失败，使用默认图标
                iconLibrary = java.util.Arrays.asList("ic_category_food", "ic_category_transport", "ic_category_shopping", 
                                  "ic_category_entertainment", "ic_category_salary", "ic_category_other");
            }
        });
    }

    @Override
    public void onEditCategory(Category category) {
        showCategoryOptionsDialog(category);
    }

    @Override
    public void onEditSubCategory(Category.SubCategory subCategory) {
        showSubCategoryOptionsDialog(subCategory);
    }

    private void showAddCategoryDialog() {
        // 创建对话框视图
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        EditText etName = dialogView.findViewById(R.id.et_category_name);
        ImageView ivIcon = dialogView.findViewById(R.id.iv_category_icon);
        
        // 使用后端返回的图标库，如果没有则使用默认
        List<String> icons = (iconLibrary != null && !iconLibrary.isEmpty()) ? iconLibrary : 
            java.util.Arrays.asList("ic_category_food", "ic_category_transport", "ic_category_shopping", 
                                  "ic_category_entertainment", "ic_category_salary", "ic_category_other");
        final String[] iconArray = icons.toArray(new String[0]);
        final int[] selectedIconIndex = {0};
        
        // 设置默认图标
        int iconResId = IconUtils.getDrawableResourceId(this, iconArray[0]);
        if (iconResId != 0) {
            ivIcon.setImageResource(iconResId);
        }
        
        // 点击图标选择器
        ivIcon.setOnClickListener(v -> showIconPickerDialog(iconArray, selectedIconIndex, ivIcon));
        
        new AlertDialog.Builder(this)
                .setTitle("添加主分类")
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        String iconIdentifier = iconArray[selectedIconIndex[0]];
                        viewModel.addCategory(name, iconIdentifier).observe(this, response -> {
                            if (response != null && response.isSuccess()) {
                                Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show();
                                viewModel.refresh();
                            } else {
                                Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(this, "请输入分类名称", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    /**
     * 显示图标选择对话框
     */
    private void showIconPickerDialog(String[] icons, int[] selectedIndex, ImageView previewImageView) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_icon_picker, null);
        RecyclerView rvIcons = dialogView.findViewById(R.id.rv_icons);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("选择图标")
                .setView(dialogView)
                .setNegativeButton("取消", null)
                .create();

        IconPickerAdapter adapter = new IconPickerAdapter(java.util.Arrays.asList(icons), (iconIdentifier, position) -> {
            selectedIndex[0] = position;
            int iconResId = IconUtils.getDrawableResourceId(this, iconIdentifier);
            if (iconResId != 0) {
                previewImageView.setImageResource(iconResId);
            }
            dialog.dismiss();
        });

        rvIcons.setLayoutManager(new GridLayoutManager(this, 4));
        rvIcons.setAdapter(adapter);
        dialog.show();
    }

    private void showCategoryOptionsDialog(Category category) {
        String[] options = {"编辑", "删除", "添加子分类"};
        new AlertDialog.Builder(this)
                .setTitle(category.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // 编辑
                            showEditCategoryDialog(category);
                            break;
                        case 1: // 删除
                            showDeleteConfirmDialog(category);
                            break;
                        case 2: // 添加子分类
                            showAddSubCategoryDialog(category);
                            break;
                    }
                })
                .show();
    }

    private void showEditCategoryDialog(Category category) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        EditText etName = dialogView.findViewById(R.id.et_category_name);
        ImageView ivIcon = dialogView.findViewById(R.id.iv_category_icon);
        
        etName.setText(category.getName());
        
        // 设置当前图标
        String currentIcon = category.getCategoryIcon();
        if (currentIcon != null && !currentIcon.isEmpty()) {
            int iconResId = IconUtils.getDrawableResourceId(this, currentIcon);
            if (iconResId != 0) {
                ivIcon.setImageResource(iconResId);
            }
        }
        
        // 使用后端返回的图标库，如果没有则使用默认
        List<String> icons = (iconLibrary != null && !iconLibrary.isEmpty()) ? iconLibrary : 
            java.util.Arrays.asList("ic_category_food", "ic_category_transport", "ic_category_shopping", 
                                  "ic_category_entertainment", "ic_category_salary", "ic_category_other");
        final String[] iconArray = icons.toArray(new String[0]);
        final int[] selectedIconIndex = {0};
        
        // 找到当前图标的索引
        for (int i = 0; i < iconArray.length; i++) {
            if (iconArray[i].equals(currentIcon)) {
                selectedIconIndex[0] = i;
                break;
            }
        }
        
        ivIcon.setOnClickListener(v -> showIconPickerDialog(iconArray, selectedIconIndex, ivIcon));
        
        new AlertDialog.Builder(this)
                .setTitle("编辑主分类")
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        category.setName(name);
                        category.setCategoryIcon(iconArray[selectedIconIndex[0]]);
                        viewModel.updateCategory(category).observe(this, response -> {
                            if (response != null && response.isSuccess()) {
                                Toast.makeText(this, "更新成功", Toast.LENGTH_SHORT).show();
                                viewModel.refresh();
                            } else {
                                Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(this, "请输入分类名称", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showDeleteConfirmDialog(Category category) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除分类 " + category.getName() + " 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    viewModel.deleteCategory(category.getId()).observe(this, response -> {
                        if (response != null && response.isSuccess()) {
                            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
                            viewModel.refresh(); // 添加刷新列表逻辑
                        } else {
                            Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showAddSubCategoryDialog(Category category) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        EditText etName = dialogView.findViewById(R.id.et_category_name);
        ImageView ivIcon = dialogView.findViewById(R.id.iv_category_icon);
            
        // 使用后端返回的图标库，如果没有则使用默认
        List<String> icons = (iconLibrary != null && !iconLibrary.isEmpty()) ? iconLibrary : 
            java.util.Arrays.asList("ic_category_food", "ic_category_transport", "ic_category_shopping", 
                                  "ic_category_entertainment", "ic_category_salary", "ic_category_other");
        final String[] iconArray = icons.toArray(new String[0]);
        final int[] selectedIconIndex = {0};
        
        // 设置默认图标
        int iconResId = IconUtils.getDrawableResourceId(this, iconArray[0]);
        if (iconResId != 0) {
            ivIcon.setImageResource(iconResId);
        }
        
        // 点击图标选择器
        ivIcon.setOnClickListener(v -> showIconPickerDialog(iconArray, selectedIconIndex, ivIcon));
        
        new AlertDialog.Builder(this)
                .setTitle("添加子分类 - " + category.getName())
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        String iconIdentifier = iconArray[selectedIconIndex[0]];
                        viewModel.addSubCategory(category.getId(), name, iconIdentifier, 0)
                                .observe(this, response -> {
                                    if (response != null && response.isSuccess()) {
                                        Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show();
                                        viewModel.refresh();
                                    } else {
                                        Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Toast.makeText(this, "请输入子分类名称", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void showSubCategoryOptionsDialog(Category.SubCategory subCategory) {
        String[] options = {"编辑", "删除"};
        new AlertDialog.Builder(this)
                .setTitle(subCategory.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // 编辑
                            showEditSubCategoryDialog(subCategory);
                            break;
                        case 1: // 删除
                            showDeleteSubCategoryConfirmDialog(subCategory);
                            break;
                    }
                })
                .show();
    }
        
    private void showEditSubCategoryDialog(Category.SubCategory subCategory) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        EditText etName = dialogView.findViewById(R.id.et_category_name);
        ImageView ivIcon = dialogView.findViewById(R.id.iv_category_icon);
            
        etName.setText(subCategory.getName());
            
        // 设置当前图标
        String currentIcon = subCategory.getCategoryIcon();
        if (currentIcon != null && !currentIcon.isEmpty()) {
            int iconResId = IconUtils.getDrawableResourceId(this, currentIcon);
            if (iconResId != 0) {
                ivIcon.setImageResource(iconResId);
            }
        }
            
        // 使用后端返回的图标库，如果没有则使用默认
        List<String> icons = (iconLibrary != null && !iconLibrary.isEmpty()) ? iconLibrary : 
            java.util.Arrays.asList("ic_category_food", "ic_category_transport", "ic_category_shopping", 
                                  "ic_category_entertainment", "ic_category_salary", "ic_category_other");
        final String[] iconArray = icons.toArray(new String[0]);
        final int[] selectedIconIndex = {0};
            
        for (int i = 0; i < iconArray.length; i++) {
            if (iconArray[i].equals(currentIcon)) {
                selectedIconIndex[0] = i;
                break;
            }
        }
            
        ivIcon.setOnClickListener(v -> showIconPickerDialog(iconArray, selectedIconIndex, ivIcon));
            
        new AlertDialog.Builder(this)
                .setTitle("编辑子分类")
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        subCategory.setName(name);
                        subCategory.setCategoryIcon(iconArray[selectedIconIndex[0]]);
                        viewModel.updateSubCategory(subCategory).observe(this, response -> {
                            if (response != null && response.isSuccess()) {
                                Toast.makeText(this, "更新成功", Toast.LENGTH_SHORT).show();
                                viewModel.refresh();
                            } else {
                                Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(this, "请输入子分类名称", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
        
    private void showDeleteSubCategoryConfirmDialog(Category.SubCategory subCategory) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除子分类 " + subCategory.getName() + " 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    viewModel.deleteSubCategory(subCategory.getId()).observe(this, response -> {
                        if (response != null && response.isSuccess()) {
                            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
                            viewModel.refresh();
                        } else {
                            Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
