package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.SubCategoryRequest;
import com.example.greenfinance.data.remote.response.BaseResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SubCategoryService {
    @GET("sub-categories")
    Call<BaseResponse<List<Object>>> getSubCategories(@Query("categoryId") long categoryId);

    @POST("sub-categories")
    Call<BaseResponse<Object>> createSubCategory(@Body SubCategoryRequest request);

    @PUT("sub-categories/update")
    Call<BaseResponse<Object>> updateSubCategory(@Body SubCategoryRequest request);

    @DELETE("sub-categories/{id}")
    Call<BaseResponse<Object>> deleteSubCategory(@Path("id") long id);
}
