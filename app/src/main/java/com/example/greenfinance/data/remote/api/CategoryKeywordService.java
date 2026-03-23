package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.CategoryKeyword;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.KeywordListResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * 分类关键词 API 服务接口
 */
public interface CategoryKeywordService {
    
    /**
     * 获取关键词列表（分页）
     * @param page 页码
     * @param size 每页数量
     * @param keyword 关键词
     * @param userId 用户 ID
     * @param matchValue 匹配值
     * @param type 匹配类型：1=主分类关键词，2=子分类关键词，3=商户名关键词
     * @param categoryId 主分类ID
     * @param subCategoryId 子分类ID
     * @return 关键词列表响应
     */
    @GET("category-keywords")
    Call<BaseResponse<KeywordListResponse>> list(
            @Query("page") int page,
            @Query("size") int size,
            @Query("keyword") String keyword,
            @Query("userId") Long userId,
            @Query("matchValue") String matchValue,
            @Query("type") Integer type,
            @Query("categoryId") Long categoryId,
            @Query("subCategoryId") Long subCategoryId
    );
    
    /**
     * 创建关键词
     * @param body 关键词对象
     * @return 创建结果
     */
    @POST("category-keywords")
    Call<BaseResponse<CategoryKeyword>> create(@Body CategoryKeyword body);
    
    /**
     * 更新关键词
     * @param body 关键词对象（包含 ID）
     * @return 更新结果
     */
    @PUT("category-keywords")
    Call<BaseResponse<CategoryKeyword>> update(@Body CategoryKeyword body);
    
    /**
     * 删除关键词
     * @param id 关键词 ID
     * @return 删除结果
     */
    @DELETE("category-keywords/{id}")
    Call<BaseResponse<Void>> delete(@Path("id") Long id);
}
