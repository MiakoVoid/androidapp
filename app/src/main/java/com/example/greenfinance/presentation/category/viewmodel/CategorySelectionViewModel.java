package com.example.greenfinance.presentation.category.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.CategoryRepository;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryRepositoryImpl;
import com.example.greenfinance.presentation.common.BaseViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类选择ViewModel
 * 负责处理分类相关的业务逻辑
 */
public class CategorySelectionViewModel extends BaseViewModel {

    private final CategoryRepository categoryRepository;
    private final MutableLiveData<Integer> currentType = new MutableLiveData<>(1);
    private final MediatorLiveData<List<Category>> mainCategories = new MediatorLiveData<>();
    private androidx.lifecycle.LiveData<BaseResponse<List<Category>>> currentSource;
    private final MutableLiveData<List<Category.SubCategory>> subCategories = new MutableLiveData<>(new ArrayList<>());

    public CategorySelectionViewModel(@NonNull Application application) {
        super(application);
        categoryRepository = CategoryRepositoryImpl.getInstance(application);
        refresh();
    }

    @Override
    public void refresh() {
        Integer type = currentType.getValue();
        if (type == null) {
            type = 1;
            currentType.setValue(type);
        }
        _loading.setValue(true);
        _error.setValue(null);
        
        // 移除旧的数据源，避免多次回调
        if (currentSource != null) {
            mainCategories.removeSource(currentSource);
        }
        
        // 使用 MediatorLiveData 监听 Repository 返回的 LiveData，它可能返回多次（先缓存后网络）
        currentSource = categoryRepository.getCategories(type);
        mainCategories.addSource(currentSource, response -> {
            _loading.setValue(false);
            if (response != null && response.isSuccess() && response.getData() != null) {
                mainCategories.setValue(response.getData());
                _error.setValue(null);
            } else if (mainCategories.getValue() == null || mainCategories.getValue().isEmpty()) {
                mainCategories.setValue(new ArrayList<>());
                _error.setValue("获取分类失败，请检查网络");
            }
        });
    }

    /**
     * 设置当前分类类型并加载主分类
     *
     * @param type 1-支出，2-收入
     */
    public void setType(int type) {
        currentType.setValue(type);
        refresh();
    }

    /**
     * 加载指定主分类下的子分类
     * 直接从已获取的主分类数据中提取子分类，避免重复网络请求
     *
     * @param categoryId 主分类ID
     */
    public void loadSubCategories(long categoryId) {
        // 初始化一个空的子分类列表，确保不会为null
        List<Category.SubCategory> result = new ArrayList<>();
        
        // 从已获取的主分类数据中查找指定ID的主分类，并获取其子分类
        List<Category> categories = mainCategories.getValue();
        if (categories != null) {
            for (Category category : categories) {
                if (category.getId() == categoryId && category.getSubCategories() != null) {
                    result.addAll(category.getSubCategories());
                    break;
                }
            }
        }
        
        // 设置子分类数据
        subCategories.setValue(result);
    }

    // Getters
    public LiveData<List<Category>> getMainCategories() {
        return mainCategories;
    }

    public LiveData<List<Category.SubCategory>> getSubCategories() {
        return subCategories;
    }

    public LiveData<Integer> getCurrentType() {
        return currentType;
    }

    public LiveData<BaseResponse<List<String>>> getIconLibrary() {
        return categoryRepository.getIconLibrary();
    }

    public LiveData<BaseResponse<Category>> addCategory(String name, String iconIdentifier) {
        Category category = new Category();
        category.setName(name);
        category.setCategoryIcon(iconIdentifier);
        category.setType(currentType.getValue() != null ? currentType.getValue() : 1);
        return categoryRepository.addCategory(category);
    }

    public LiveData<BaseResponse<Category>> updateCategory(Category category) {
        return categoryRepository.updateCategory(category);
    }

    public LiveData<BaseResponse<Void>> deleteCategory(Long id) {
        return categoryRepository.deleteCategory(id);
    }

    /**
     * 添加子分类
     *
     * @param categoryId 主分类 ID
     * @param name 子分类名称
     * @param iconIdentifier 图标标识符
     * @param sortOrder 排序顺序
     * @return LiveData<BaseResponse<Object>>
     */
    public LiveData<BaseResponse<Object>> addSubCategory(long categoryId, String name, String iconIdentifier, int sortOrder) {
        Category.SubCategory subCategory = new Category.SubCategory();
        subCategory.setCategoryId(categoryId);
        subCategory.setName(name);
        subCategory.setCategoryIcon(iconIdentifier);
        subCategory.setSortOrder(sortOrder);
        return categoryRepository.addSubCategory(subCategory);
    }

    /**
     * 更新子分类
     *
     * @param subCategory 子分类对象
     * @return LiveData<BaseResponse<Object>>
     */
    public LiveData<BaseResponse<Object>> updateSubCategory(Category.SubCategory subCategory) {
        return categoryRepository.updateSubCategory(subCategory);
    }

    /**
     * 删除子分类
     *
     * @param id 子分类 ID
     * @return LiveData<BaseResponse<Object>>
     */
    public LiveData<BaseResponse<Object>> deleteSubCategory(Long id) {
        return categoryRepository.deleteSubCategory(id);
    }
}
