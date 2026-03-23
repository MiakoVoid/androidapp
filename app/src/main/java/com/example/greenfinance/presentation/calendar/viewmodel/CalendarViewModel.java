package com.example.greenfinance.presentation.calendar.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.CalendarSummaryRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.SystemConfigRepositoryImpl;
import com.example.greenfinance.presentation.calendar.model.MonthlySummaryResult;
import com.example.greenfinance.presentation.common.BaseViewModel;
import java.util.Calendar;
import java.util.List;

public class CalendarViewModel extends BaseViewModel {

    private final BillRepositoryImpl billRepository;
    private final CalendarSummaryRepositoryImpl calendarSummaryRepository;

    private final MutableLiveData<MonthlySummaryResult> monthSummary = new MutableLiveData<>();
    public final LiveData<MonthlySummaryResult> getMonthSummary() { return monthSummary; }

    private final MutableLiveData<List<Bill>> dailyBills = new MutableLiveData<>();
    public final LiveData<List<Bill>> getDailyBills() { return dailyBills; }

    private Calendar selectedDate;
    private Calendar currentMonth;

    public CalendarViewModel(@NonNull Application application) {
        super(application);
        billRepository = BillRepositoryImpl.getInstance(application);
        calendarSummaryRepository = new CalendarSummaryRepositoryImpl(billRepository, SystemConfigRepositoryImpl.getInstance());
        
        selectedDate = Calendar.getInstance();
        currentMonth = (Calendar) selectedDate.clone();
        currentMonth.set(Calendar.DAY_OF_MONTH, 1);
    }

    public void setMonth(Calendar month) {
        this.currentMonth = (Calendar) month.clone();
        this.currentMonth.set(Calendar.DAY_OF_MONTH, 1);
    }

    public void setSelectedDate(Calendar date) {
        this.selectedDate = (Calendar) date.clone();
    }

    @Override
    public void refresh() {
        requestMonthlySummary();
        loadBillsForSelectedDate();
    }

    public void requestMonthlySummary() {
        if (currentMonth == null) return;
        _loading.setValue(true);
        observeOnce(calendarSummaryRepository.getMonthlySummary((Calendar) currentMonth.clone()), result -> {
            _loading.setValue(false);
            if (result != null) {
                monthSummary.setValue(result);
            }
        });
    }

    public void loadBillsForSelectedDate() {
        if (selectedDate == null) return;
        Calendar start = (Calendar) selectedDate.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        
        Calendar end = (Calendar) selectedDate.clone();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);

        // Simple format for query
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.CHINA);
        
        observeOnce(billRepository.getBillList(1, 100, sdf.format(start.getTime()), sdf.format(end.getTime()), null, null, null), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                dailyBills.setValue(response.getData().getRecords());
            }
        });
    }
}
