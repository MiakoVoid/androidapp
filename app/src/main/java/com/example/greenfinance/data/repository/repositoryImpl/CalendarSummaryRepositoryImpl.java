package com.example.greenfinance.data.repository.repositoryImpl;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.BillListResponse;
import com.example.greenfinance.data.repository.BillRepository;
import com.example.greenfinance.data.repository.SystemConfigRepository;
import com.example.greenfinance.presentation.calendar.model.MonthlySummaryResult;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CalendarSummaryRepositoryImpl {
    private final BillRepository billRepository;
    private final SystemConfigRepository systemConfigRepository;

    public CalendarSummaryRepositoryImpl(BillRepository billRepository, SystemConfigRepository systemConfigRepository) {
        this.billRepository = billRepository;
        this.systemConfigRepository = systemConfigRepository;
    }

    public LiveData<MonthlySummaryResult> getMonthlySummary(Calendar month) {
        MediatorLiveData<MonthlySummaryResult> resultLiveData = new MediatorLiveData<>();
        
        // Prepare date range for the month
        Calendar start = (Calendar) month.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        
        Calendar end = (Calendar) month.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
        SimpleDateFormat daySdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

        // Fetch bill list to get dates with bills
        LiveData<BaseResponse<BillListResponse>> billListSource = billRepository.getBillList(
                1, 1000, sdf.format(start.getTime()), sdf.format(end.getTime()), null, null, null);
        
        // Fetch statistics
        LiveData<BaseResponse<Map<String, BigDecimal>>> statsSource = billRepository.getBillStatistics();
        
        resultLiveData.addSource(billListSource, billListResponse -> {
            checkAndCombine(resultLiveData, billListSource, statsSource, daySdf);
        });
        
        resultLiveData.addSource(statsSource, statsResponse -> {
            checkAndCombine(resultLiveData, billListSource, statsSource, daySdf);
        });

        return resultLiveData;
    }

    private void checkAndCombine(MediatorLiveData<MonthlySummaryResult> resultLiveData,
                                LiveData<BaseResponse<BillListResponse>> billListSource,
                                LiveData<BaseResponse<Map<String, BigDecimal>>> statsSource,
                                SimpleDateFormat daySdf) {
        
        BaseResponse<BillListResponse> billListResponse = billListSource.getValue();
        BaseResponse<Map<String, BigDecimal>> statsResponse = statsSource.getValue();
        
        if (billListResponse != null && statsResponse != null) {
            resultLiveData.removeSource(billListSource);
            resultLiveData.removeSource(statsSource);
            
            MonthlySummaryResult result = new MonthlySummaryResult();
            
            if (statsResponse.isSuccess() && statsResponse.getData() != null) {
                Map<String, BigDecimal> data = statsResponse.getData();
                BigDecimal income = pick(data, "monthIncome", "income", "totalIncome", "in", "incomeAmount");
                BigDecimal expense = pick(data, "monthExpense", "expense", "totalExpense", "out", "expenseAmount");
                
                result.setSuccess(true);
                result.setIncome(income);
                result.setExpense(expense);
                result.setBalance(income.subtract(expense));
            } else {
                result.setSuccess(false);
                result.setMessage("获取统计失败");
            }
            
            if (billListResponse.isSuccess() && billListResponse.getData() != null) {
                Set<String> billDates = new HashSet<>();
                for (Bill bill : billListResponse.getData().getRecords()) {
                    if (bill.getBillTime() != null) {
                        billDates.add(daySdf.format(bill.getBillTime()));
                    }
                }
                result.setBillDates(billDates);
            }
            
            resultLiveData.setValue(result);
        }
    }

    private static BigDecimal pick(Map<String, BigDecimal> map, String... keys) {
        if (map == null || keys == null) {
            return BigDecimal.ZERO;
        }
        for (String key : keys) {
            if (key == null) {
                continue;
            }
            BigDecimal value = map.get(key);
            if (value != null) {
                return value;
            }
        }
        return BigDecimal.ZERO;
    }
}
