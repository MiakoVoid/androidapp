package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

public interface CategoryRepository {
    /**
     * 获取分类列表
     * @param type 1=支出，2=收入
     * @return 分类列表
     */
    LiveData<BaseResponse<List<Category>>> getCategories(int type);

    /**
     * 添加分类
     * @param category 分类对象
     * @return 结果
     */
    LiveData<BaseResponse<Category>> addCategory(Category category);

    /**
     * 更新分类
     * @param category 分类对象
     * @return 结果
     */
    LiveData<BaseResponse<Category>> updateCategory(Category category);

    /**
     * 删除分类
     * @param id 分类 ID
     * @return 结果
     */
    LiveData<BaseResponse<Void>> deleteCategory(Long id);

    /**
     * 添加子分类
     * @param subCategory 子分类对象
     * @return 结果
     */
    LiveData<BaseResponse<Object>> addSubCategory(Category.SubCategory subCategory);

    /**
     * 更新子分类
     * @param subCategory 子分类对象
     * @return 结果
     */
    LiveData<BaseResponse<Object>> updateSubCategory(Category.SubCategory subCategory);

    /**
     * 删除子分类
     * @param id 子分类 ID
     * @return 结果
     */
    LiveData<BaseResponse<Object>> deleteSubCategory(Long id);

    /**
     * 获取图标库列表
     * @return 结果
     */
    LiveData<BaseResponse<List<String>>> getIconLibrary();
}