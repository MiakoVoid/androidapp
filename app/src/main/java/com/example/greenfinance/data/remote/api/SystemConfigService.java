package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.SystemConfig;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface SystemConfigService {
    @GET("system-configs")
    Call<BaseResponse<List<SystemConfig>>> list(
            @Query("page") Integer page,
            @Query("size") Integer size
    );

    @GET("system-configs/value")
    Call<BaseResponse<Object>> getConfigValue(@Query("configKey") String configKey);

    @PUT("system-configs")
    Call<BaseResponse<Object>> updateSystemConfig(@Body SystemConfig config);

    @POST("system-configs")
    Call<BaseResponse<Object>> createSystemConfig(@Body SystemConfig config);
}
