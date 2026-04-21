package com.example.greenfinance.presentation.calendar.view;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.greenfinance.common.util.SwipeGestureDetector;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.model.BillType;
import com.example.greenfinance.databinding.FragmentCalendarBinding;
import com.example.greenfinance.presentation.bill.adapter.BillAdapter;
import com.example.greenfinance.presentation.calendar.adapter.CalendarAdapter;
import com.example.greenfinance.presentation.bill.view.ManualBillingActivity;
import com.example.greenfinance.presentation.calendar.view.CalendarSettingsBottomSheet;
import com.example.greenfinance.presentation.calendar.viewmodel.CalendarViewModel;

import com.google.android.material.appbar.AppBarLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment {

    private FragmentCalendarBinding binding;
    private CalendarViewModel viewModel;
    private CalendarAdapter calendarAdapter;
    private BillAdapter billAdapter;
    
    private Calendar currentMonth;
    private Calendar selectedDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCalendarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(CalendarViewModel.class);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setViewModel(viewModel);
        
        setupRecyclerViews();
        setupListeners();
        observeViewModel();
        
        currentMonth = Calendar.getInstance();
        currentMonth.set(Calendar.DAY_OF_MONTH, 1);
        selectedDate = Calendar.getInstance();
        
        updateMonthView();
        viewModel.refresh();
    }

    private void setupRecyclerViews() {
        calendarAdapter = new CalendarAdapter(getContext(), date -> {
            if (selectedDate != null && isSameDay(selectedDate, date)) return;
            selectedDate = (Calendar) date.clone();
            viewModel.setSelectedDate(date);
            calendarAdapter.setSelectedDate(date);
            viewModel.loadBillsForSelectedDate();
            updateDailySummary();
        });
        
        binding.rvCalendarDays.setLayoutManager(new GridLayoutManager(getContext(), 7));
        binding.rvCalendarDays.setAdapter(calendarAdapter);
        
        billAdapter = new BillAdapter(bill -> {
            if (bill != null && bill.getId() != null) {
                android.content.Intent intent = new android.content.Intent(getContext(), com.example.greenfinance.presentation.bill.view.BillDetailActivity.class);
                intent.putExtra("id", bill.getId());
                startActivity(intent);
            }
        });
        binding.rvDailyBills.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvDailyBills.setAdapter(billAdapter);
    }

    private boolean isSameDay(Calendar c1, Calendar c2) {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
               c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH) &&
               c1.get(Calendar.DAY_OF_MONTH) == c2.get(Calendar.DAY_OF_MONTH);
    }

    private void setupListeners() {
        binding.btnPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            viewModel.setMonth(currentMonth);
            updateMonthView();
            viewModel.requestMonthlySummary();
            animateMonthChange(true);
        });

        binding.btnNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            viewModel.setMonth(currentMonth);
            updateMonthView();
            viewModel.requestMonthlySummary();
            animateMonthChange(false);
        });

        binding.btnToday.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();
            if (isSameDay(selectedDate, today) && currentMonth.get(Calendar.MONTH) == today.get(Calendar.MONTH)) return;
            
            currentMonth = (Calendar) today.clone();
            currentMonth.set(Calendar.DAY_OF_MONTH, 1);
            selectedDate = (Calendar) today.clone();
            viewModel.setMonth(currentMonth);
            viewModel.setSelectedDate(selectedDate);
            calendarAdapter.setSelectedDate(selectedDate);
            updateMonthView();
            viewModel.refresh();
        });

        binding.appBarCalendar.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            float totalRange = appBarLayout.getTotalScrollRange();
            if (totalRange == 0) return;
            
            float percentage = (float) Math.abs(verticalOffset) / totalRange;
            
            // 优化折叠逻辑
            if (binding.rvCalendarDays.getChildCount() > 0) {
                int selectedRow = calendarAdapter.getSelectedRowIndex();
                View firstChild = binding.rvCalendarDays.getChildAt(0);
                if (firstChild != null) {
                    int rowHeight = firstChild.getHeight();
                    float translationY = -selectedRow * rowHeight * percentage;
                    binding.rvCalendarDays.setTranslationY(translationY);
                }
            }
        });
        
        // 左右滑动切换月份
        GestureDetector gestureDetector = new GestureDetector(getContext(), new SwipeGestureDetector(new SwipeGestureDetector.OnSwipeListener() {
            @Override
            public void onSwipeLeft() {
                binding.btnNextMonth.performClick();
            }

            @Override
            public void onSwipeRight() {
                binding.btnPrevMonth.performClick();
            }

            @Override
            public void onSwipeUp() {}
            @Override
            public void onSwipeDown() {}
            @Override
            public void onClick() {}
        }));
        
        binding.rvCalendarDays.addOnItemTouchListener(new androidx.recyclerview.widget.RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull androidx.recyclerview.widget.RecyclerView rv, @NonNull MotionEvent e) {
                gestureDetector.onTouchEvent(e);
                return false;
            }
        });

        binding.swipeRefresh.setColorSchemeResources(com.example.greenfinance.R.color.primary_color);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());

        // 添加账单按钮
        binding.btnAddBillQuick.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(getContext(), ManualBillingActivity.class);
            if (selectedDate != null) {
                intent.putExtra("selected_date_millis", selectedDate.getTimeInMillis());
            }
            startActivity(intent);
        });

        // 更多/设置按钮
        binding.btnMore.setOnClickListener(v -> {
            CalendarSettingsBottomSheet bottomSheet = new CalendarSettingsBottomSheet();
            bottomSheet.setOnSettingsChangedListener(() -> {
                // 设置更改后刷新日历视图
                updateMonthView();
                viewModel.refresh();
            });
            bottomSheet.show(getChildFragmentManager(), "CalendarSettingsBottomSheet");
        });
    }

    private void animateMonthChange(boolean isPrev) {
        float startTranslationX = isPrev ? -100f : 100f;
        binding.rvCalendarDays.setAlpha(0f);
        binding.rvCalendarDays.setTranslationX(startTranslationX);
        binding.rvCalendarDays.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(300)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    private void observeViewModel() {
        viewModel.getMonthSummary().observe(getViewLifecycleOwner(), summary -> {
            if (summary != null) {
                binding.tvMonthIncome.setText(String.format(Locale.CHINA, "收 %.2f", summary.getIncome().doubleValue()));
                binding.tvMonthExpense.setText(String.format(Locale.CHINA, "支 %.2f", summary.getExpense().doubleValue()));
                binding.tvMonthBalance.setText(String.format(Locale.CHINA, "余 %.2f", summary.getBalance().doubleValue()));
                
                calendarAdapter.setBillDates(summary.getBillDates());
            }
        });

        viewModel.getDailyBills().observe(getViewLifecycleOwner(), bills -> {
            binding.swipeRefresh.setRefreshing(false);
            if (bills == null || bills.isEmpty()) {
                billAdapter.setBills(new ArrayList<>());
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                binding.rvDailyBills.setVisibility(View.GONE);
                setAppBarScrollable(false);
            } else {
                billAdapter.setBills(bills);
                binding.layoutEmptyState.setVisibility(View.GONE);
                binding.rvDailyBills.setVisibility(View.VISIBLE);
                setAppBarScrollable(true);
            }
            updateDailySummary();
        });

        viewModel.loading.observe(getViewLifecycleOwner(), loading -> {
            if (loading != null && !loading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }

    private void setAppBarScrollable(boolean scrollable) {
        if (binding == null) return;
        
        AppBarLayout.LayoutParams toolbarParams = (AppBarLayout.LayoutParams) binding.collapsingToolbarCalendar.getLayoutParams();
        AppBarLayout.LayoutParams summaryParams = (AppBarLayout.LayoutParams) binding.cardDailySummary.getLayoutParams();
        
        if (scrollable) {
            toolbarParams.setScrollFlags(AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL | AppBarLayout.LayoutParams.SCROLL_FLAG_EXIT_UNTIL_COLLAPSED);
            summaryParams.setScrollFlags(AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL);
            binding.cardDailySummary.setVisibility(View.VISIBLE);
        } else {
            toolbarParams.setScrollFlags(0);
            summaryParams.setScrollFlags(0);
            binding.cardDailySummary.setVisibility(View.GONE);
            binding.appBarCalendar.setExpanded(true, true);
        }
        
        binding.collapsingToolbarCalendar.setLayoutParams(toolbarParams);
        binding.cardDailySummary.setLayoutParams(summaryParams);
    }

    private void updateMonthView() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年M月", Locale.CHINA);
        binding.tvYearMonth.setText(sdf.format(currentMonth.getTime()));
        
        List<Calendar> days = new ArrayList<>();
        Calendar cal = (Calendar) currentMonth.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        
        int targetMonth = cal.get(Calendar.MONTH);
        
        // 计算月初前面的补白日期
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK); // 1 (Sun) to 7 (Sat)
        int paddingDays = firstDayOfWeek - 1;
        
        // 动态计算需要的总天数（只补齐最后一行，不多余补白）
        int daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
        int totalItems = paddingDays + daysInMonth;
        int remainingInRow = totalItems % 7;
        if (remainingInRow > 0) {
            totalItems += (7 - remainingInRow);
        }
        
        cal.add(Calendar.DAY_OF_MONTH, -paddingDays);
        for (int i = 0; i < totalItems; i++) {
            Calendar day = (Calendar) cal.clone();
            // 优化：只展示选中月份的日期，非本月日期传 null
            if (day.get(Calendar.MONTH) == targetMonth) {
                days.add(day);
            } else {
                days.add(null);
            }
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        
        calendarAdapter.setDays(days);
        calendarAdapter.setSelectedDate(selectedDate);
    }

    private void updateDailySummary() {
        if (selectedDate == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("M月d日", Locale.CHINA);
        
        List<com.example.greenfinance.data.model.Bill> bills = viewModel.getDailyBills().getValue();
        double dailyExpense = 0;
        double dailyIncome = 0;
        if (bills != null) {
            for (com.example.greenfinance.data.model.Bill bill : bills) {
                if (bill.getType() == BillType.EXPENSE) dailyExpense += bill.getAmount().doubleValue();
                else dailyIncome += bill.getAmount().doubleValue();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}