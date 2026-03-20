package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface CategoryService {
    /**
     * 获取所有分类（含子分类）
     * @param type 1=支出，2=收入
     * @return 分类列表
     */
    @GET("categories")
    Call<BaseResponse<List<Category>>> getCategories(@Query("type") int type);

    /**
     * 添加分类
     * @param category 分类对象
     * @return 添加结果
     */
    @POST("categories")
    Call<BaseResponse<Category>> addCategory(@Body Category category);

    /**
     * 更新分类
     * @param category 分类对象
     * @return 更新结果
     */
    @PUT("categories/update")
    Call<BaseResponse<Category>> updateCategory(@Body Category category);

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    @DELETE("categories/{id}")
    Call<BaseResponse<Void>> deleteCategory(@Path("id") Long id);

    /**
     * 获取图标库列表
     * @return 图标列表
     */
    @GET("categories/icon-library")
    Call<BaseResponse<List<String>>> getIconLibrary();
}