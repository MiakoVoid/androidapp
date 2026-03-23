package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.data.local.AppDatabase;
import com.example.greenfinance.data.local.dao.BillDao;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.BillService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.repository.BillRepository;

import android.content.Context;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BillRepositoryImpl implements BillRepository {
    private static final String TAG = "BillRepositoryImpl";
    private static BillRepositoryImpl instance;
    private final BillService billService;
    private final BillDao billDao;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private BillRepositoryImpl(Context context) {
        billService = ApiClient.getBillService();
        billDao = AppDatabase.getInstance(context).billDao();
    }

    public static BillRepositoryImpl getInstance(Context context) {
        if (instance == null) {
            instance = new BillRepositoryImpl(context);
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
                            BaseResponse<BillListResponse> body = response.body();
                            liveData.setValue(body);
                            if (body.isSuccess() && body.getData() != null) {
                                List<Bill> records = body.getData().getRecords();
                                if (records != null && !records.isEmpty()) {
                                    executor.execute(() -> billDao.insertBills(records));
                                }
                            }
                        } else {
                            Log.e(TAG, "获取账单列表失败: " + response.message());
                            fallbackToLocal(liveData);
                        }
                    }

                    @Override
                    public void onFailure(Call<BaseResponse<BillListResponse>> call, Throwable t) {
                        Log.e(TAG, "获取账单列表网络错误: " + t.getMessage(), t);
                        fallbackToLocal(liveData);
                    }
                });
        
        return liveData;
    }

    private void fallbackToLocal(MutableLiveData<BaseResponse<BillListResponse>> liveData) {
        // 尝试从本地加载（简单实现，不考虑分页和过滤条件）
        billDao.getAllBills().observeForever(bills -> {
            if (bills != null && !bills.isEmpty()) {
                BaseResponse<BillListResponse> localResponse = new BaseResponse<>();
                localResponse.setSuccess(true);
                localResponse.setMessage("已加载本地缓存数据");
                BillListResponse listResponse = new BillListResponse();
                listResponse.setRecords(bills);
                listResponse.setTotal(bills.size());
                listResponse.setSize(bills.size());
                listResponse.setCurrent(1);
                listResponse.setPages(1);
                localResponse.setData(listResponse);
                liveData.setValue(localResponse);
            } else {
                liveData.setValue(null);
            }
        });
    }

    @Override
    public LiveData<BaseResponse<BillListResponse>> searchBills(
            int page,
            int size,
            String keyword,
            String remark,
            String merchant,
            BigDecimal originalAmount,
            BigDecimal refundAmount,
            BigDecimal amount) {
        
        MutableLiveData<BaseResponse<BillListResponse>> liveData = new MutableLiveData<>();
        
        billService.searchBills(page, size, keyword, remark, merchant, originalAmount, refundAmount, amount)
                .enqueue(new Callback<BaseResponse<BillListResponse>>() {
                    @Override
                    public void onResponse(Call<BaseResponse<BillListResponse>> call, 
                                         Response<BaseResponse<BillListResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            liveData.setValue(response.body());
                        } else {
                            Log.e(TAG, "搜索账单失败: " + response.message());
                            liveData.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<BaseResponse<BillListResponse>> call, Throwable t) {
                        Log.e(TAG, "搜索账单网络错误: " + t.getMessage(), t);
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
    @Override
    public LiveData<BaseResponse<Bill>> saveBill(Bill bill) {
        MutableLiveData<BaseResponse<Bill>> liveData = new MutableLiveData<>();
        
        billService.createBill(bill).enqueue(new Callback<BaseResponse<Bill>>() {
            @Override
            public void onResponse(Call<BaseResponse<Bill>> call, Response<BaseResponse<Bill>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Bill> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess() && body.getData() != null) {
                        executor.execute(() -> billDao.insertBills(Collections.singletonList(body.getData())));
                        com.example.greenfinance.common.event.DataRefreshBus.notifyChanged();
                    }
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
    
    /**
     * 更新账单
     * @param bill 账单对象（必须包含ID）
     * @return 更新结果LiveData
     */
    @Override
    public LiveData<BaseResponse<Bill>> updateBill(Bill bill) {
        MutableLiveData<BaseResponse<Bill>> liveData = new MutableLiveData<>();
        
        if (bill.getId() == null) {
            Log.e(TAG, "更新账单失败: 账单ID不能为空");
            BaseResponse<Bill> errorResponse = new BaseResponse<>();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("账单ID不能为空");
            liveData.setValue(errorResponse);
            return liveData;
        }
        
        billService.updateBill(bill).enqueue(new Callback<BaseResponse<Bill>>() {
            @Override
            public void onResponse(Call<BaseResponse<Bill>> call, Response<BaseResponse<Bill>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Bill> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess() && body.getData() != null) {
                        executor.execute(() -> billDao.insertBills(Collections.singletonList(body.getData())));
                        com.example.greenfinance.common.event.DataRefreshBus.notifyChanged();
                    }
                } else {
                    Log.e(TAG, "更新账单失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Bill>> call, Throwable t) {
                Log.e(TAG, "更新账单网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        
        return liveData;
    }
    
    /**
     * 删除账单
     * @param id 账单ID
     * @return 删除结果LiveData
     */
    public LiveData<BaseResponse<Void>> deleteBill(long id) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        
        billService.deleteBill(id).enqueue(new Callback<BaseResponse<Void>>() {
            @Override
            public void onResponse(Call<BaseResponse<Void>> call, Response<BaseResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Void> body = response.body();
                    liveData.setValue(body);
                    if (body.isSuccess()) {
                        executor.execute(() -> billDao.deleteById(id));
                        com.example.greenfinance.common.event.DataRefreshBus.notifyChanged();
                    }
                } else {
                    Log.e(TAG, "删除账单失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Void>> call, Throwable t) {
                Log.e(TAG, "删除账单网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Map<String, BigDecimal>>> getBillStatistics() {
        MutableLiveData<BaseResponse<Map<String, BigDecimal>>> liveData = new MutableLiveData<>();

        billService.getBillStatistics().enqueue(new Callback<BaseResponse<Map<String, BigDecimal>>>() {
            @Override
            public void onResponse(Call<BaseResponse<Map<String, BigDecimal>>> call,
                                   Response<BaseResponse<Map<String, BigDecimal>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "获取统计数据失败：" + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Map<String, BigDecimal>>> call, Throwable t) {
                Log.e(TAG, "获取统计数据网络错误：" + t.getMessage(), t);
                liveData.setValue(null);
            }
        });

        return liveData;
    }
}
