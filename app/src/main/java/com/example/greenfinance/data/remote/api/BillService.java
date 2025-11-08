package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Body;

public interface BillService {
    /**
     * 获取账单列表
     * @param page 页码
     * @param size 每页条数
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param categoryId 分类ID
     * @param merchant 商户名称
     * @param type 账单类型 1=支出，2=收入
     * @return 账单列表响应
     */
    @GET("bills/list")
    Call<BaseResponse<BillListResponse>> getBillList(
            @Query("page") int page,
            @Query("size") int size,
            @Query("startTime") String startTime,
            @Query("endTime") String endTime,
            @Query("categoryId") Long categoryId,
            @Query("merchant") String merchant,
            @Query("type") Integer type
    );

    /**
     * 获取账单详情
     * @param id 账单ID
     * @return 账单详情响应
     */
    @GET("bills/{id}")
    Call<BaseResponse<Bill>> getBillDetail(@Path("id") long id);
    
    /**
     * 创建账单
     * @param bill 账单对象
     * @return 创建结果
     */
    @POST("bills/add")
    Call<BaseResponse<Bill>> createBill(@Body Bill bill);
}