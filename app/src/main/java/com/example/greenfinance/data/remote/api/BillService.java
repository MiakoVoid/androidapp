package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;

import com.example.greenfinance.data.remote.response.BillStatistics;

import java.math.BigDecimal;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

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
     * 模糊查询账单
     * @param page 页码
     * @param size 每页条数
     * @param keyword 搜索关键字
     * @param remark 备注
     * @param merchant 商户名
     * @param originalAmount 原始金额
     * @param refundAmount 退款金额
     * @param amount 实际金额
     * @return 账单列表响应
     */
    @GET("bills/search")
    Call<BaseResponse<BillListResponse>> searchBills(
            @Query("page") int page,
            @Query("size") int size,
            @Query("keyword") String keyword,
            @Query("remark") String remark,
            @Query("merchant") String merchant,
            @Query("originalAmount") BigDecimal originalAmount,
            @Query("refundAmount") BigDecimal refundAmount,
            @Query("amount") BigDecimal amount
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

    /**
     * 更新账单
     * @param bill 账单对象
     * @return 更新结果
     */
    @PUT("bills/update")
    Call<BaseResponse<Bill>> updateBill(@Body Bill bill);
    
    /**
     * 删除账单
     * @param id 账单ID
     * @return 删除结果
     */
    @DELETE("bills/{id}")
    Call<BaseResponse<Void>> deleteBill(@Path("id") long id);

    @GET("bills/statistics")
    Call<BaseResponse<BillStatistics>> getBillStatistics();
}
