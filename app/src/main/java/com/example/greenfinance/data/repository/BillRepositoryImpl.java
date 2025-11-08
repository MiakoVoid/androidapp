package com.example.greenfinance.data.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.BillService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.remote.api.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BillRepositoryImpl {
    private static final String TAG = "BillRepositoryImpl";
    private static BillRepositoryImpl instance;
    private final BillService billService;

    private BillRepositoryImpl() {
        billService = ApiClient.getBillService();
    }

    public static BillRepositoryImpl getInstance() {
        if (instance == null) {
            instance = new BillRepositoryImpl();
        }
        return instance;
    }

    /**
     * 获取账单列表
     * @param page 页码
     * @param size 每页条数
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param categoryId 分类ID
     * @param merchant 商户名称
     * @param type 账单类型 1=支出，2=收入
     * @return 账单列表LiveData
     */
    public LiveData<BaseResponse<BillListResponse>> getBillList(
            int page, 
            int size, 
            String startTime, 
            String endTime, 
            Long categoryId, 
            String merchant, 
            Integer type) {
        
        MutableLiveData<BaseResponse<BillListResponse>> liveData = new MutableLiveData<>();
        
        billService.getBillList(page, size, startTime, endTime, categoryId, merchant, type)
                .enqueue(new Callback<BaseResponse<BillListResponse>>() {
                    @Override
                    public void onResponse(Call<BaseResponse<BillListResponse>> call, 
                                         Response<BaseResponse<BillListResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            liveData.setValue(response.body());
                        } else {
                            Log.e(TAG, "获取账单列表失败: " + response.message());
                            liveData.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<BaseResponse<BillListResponse>> call, Throwable t) {
                        Log.e(TAG, "获取账单列表网络错误: " + t.getMessage(), t);
                        liveData.setValue(null);
                    }
                });
        
        return liveData;
    }

    /**
     * 获取账单详情
     * @param id 账单ID
     * @return 账单详情LiveData
     */
    public LiveData<BaseResponse<Bill>> getBillDetail(long id) {
        MutableLiveData<BaseResponse<Bill>> liveData = new MutableLiveData<>();
        
        billService.getBillDetail(id).enqueue(new Callback<BaseResponse<Bill>>() {
            @Override
            public void onResponse(Call<BaseResponse<Bill>> call, Response<BaseResponse<Bill>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "获取账单详情失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Bill>> call, Throwable t) {
                Log.e(TAG, "获取账单详情网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        
        return liveData;
    }
    
    /**
     * 创建账单
     * @param bill 账单对象
     * @return 创建结果LiveData
     */
    public LiveData<BaseResponse<Bill>> saveBill(Bill bill) {
        MutableLiveData<BaseResponse<Bill>> liveData = new MutableLiveData<>();
        
        billService.createBill(bill).enqueue(new Callback<BaseResponse<Bill>>() {
            @Override
            public void onResponse(Call<BaseResponse<Bill>> call, Response<BaseResponse<Bill>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "创建账单失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Bill>> call, Throwable t) {
                Log.e(TAG, "创建账单网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        
        return liveData;
    }
}