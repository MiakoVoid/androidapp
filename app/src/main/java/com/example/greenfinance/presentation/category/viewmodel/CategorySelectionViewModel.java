package com.example.greenfinance.presentation.category.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.repository.CategoryRepositoryImpl;
import com.example.greenfinance.domain.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类选择ViewModel
 * 负责处理分类相关的业务逻辑
 */
public class CategorySelectionViewModel extends AndroidViewModel {

    private CategoryRepository categoryRepository;
    private MutableLiveData<List<Category>> mainCategories = new MutableLiveData<>();
    private MutableLiveData<List<Category.SubCategory>> subCategories = new MutableLiveData<>();
    private MutableLiveData<Integer> currentType = new MutableLiveData<>();

    public CategorySelectionViewModel(@NonNull Application application) {
        super(application);
        categoryRepository = CategoryRepositoryImpl.getInstance();
    }

    /**
     * 设置当前分类类型并加载主分类
     *
     * @param type 1-支出，2-收入
     */
    public void setType(int type) {
        currentType.setValue(type);
        loadMainCategories(type);
    }

    /**
     * 加载主分类数据
     *
     * @param type 1-支出，2-收入
     */
    public void loadMainCategories(int type) {
        categoryRepository.getCategories(type).observeForever(response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                mainCategories.setValue(response.getData());
            }
        });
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
        if (mainCategories.getValue() != null) {
            for (Category category : mainCategories.getValue()) {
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
}