package com.example.greenfinance.domain.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;

public interface BillRepository {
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
    LiveData<BaseResponse<BillListResponse>> getBillList(
            int page,
            int size,
            String startTime,
            String endTime,
            Long categoryId,
            String merchant,
            Integer type);

    /**
     * 获取账单详情
     * @param id 账单ID
     * @return 账单详情LiveData
     */
    LiveData<BaseResponse<Bill>> getBillDetail(long id);
}