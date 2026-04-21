package com.example.greenfinance.data.repository;

import androidx.lifecycle.LiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;

import com.example.greenfinance.data.remote.response.BillStatistics;

import java.math.BigDecimal;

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

    /**
     * 创建账单
     * @param bill 账单对象
     * @return 创建结果LiveData
     */
    LiveData<BaseResponse<Bill>> saveBill(Bill bill);

    /**
     * 更新账单
     * @param bill 账单对象（必须包含ID）
     * @return 更新结果LiveData
     */
    LiveData<BaseResponse<Bill>> updateBill(Bill bill);

    /**
     * 删除账单
     * @param id 账单ID
     * @return 删除结果LiveData
     */
    LiveData<BaseResponse<Void>> deleteBill(long id);

    /**
     * 获取账单统计数据
     * @return 统计数据LiveData
     */
    LiveData<BaseResponse<BillStatistics>> getBillStatistics();

    /**
     * 模糊查询账单
     * @param page 页码
     * @param size 每页条数
     * @param keyword 关键字
     * @param remark 备注
     * @param merchant 商户
     * @param originalAmount 原始金额
     * @param refundAmount 退款金额
     * @param amount 实际金额
     * @return 账单列表LiveData
     */
    LiveData<BaseResponse<BillListResponse>> searchBills(
            int page,
            int size,
            String keyword,
            String remark,
            String merchant,
            BigDecimal originalAmount,
            BigDecimal refundAmount,
            BigDecimal amount);
}