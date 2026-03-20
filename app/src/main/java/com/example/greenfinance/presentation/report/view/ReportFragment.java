package com.example.greenfinance.presentation.report.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.data.model.CategoryExpense;
import com.example.greenfinance.data.model.DailyExpense;
import com.example.greenfinance.data.model.ExpectedExpense;
import com.example.greenfinance.data.model.FinancialAdvice;
import com.example.greenfinance.presentation.report.viewmodel.ReportViewModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportFragment extends Fragment {

    private SwipeRefreshLayout swipeRefreshLayout;
    private PieChart pieChart;
    private LineChart lineChart;
    private View layoutPieEmpty;
    private View layoutTrendEmpty;
    private MaterialButtonToggleGroup toggleGroupDimension;
    private View layoutDailyPicker;
    private View layoutMonthlyPicker;
    private TextView tvSelectedDate;
    private Spinner spinnerYear;
    private Spinner spinnerMonth;
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private MaterialCardView cardComparison;
    private TextView tvMomValue;
    private com.google.android.material.progressindicator.LinearProgressIndicator progressBudget;
    private TextView tvBudgetStatus;
    private TextView tvBudgetPercent;
    private MaterialCardView cardAdvice;
    private TextView tvAdviceContent;
    private MaterialCardView cardExpected;
    private LinearLayout containerExpected;
    private View layoutSkeleton;
    private View layoutError;
    private View layoutContent;
    private TextView tvErrorMsg;
    private Button btnRetry;
    private ReportViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ReportViewModel.class);

        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh);
        pieChart = view.findViewById(R.id.pie_chart);
        lineChart = view.findViewById(R.id.line_chart);
        layoutPieEmpty = view.findViewById(R.id.layout_pie_empty);
        layoutTrendEmpty = view.findViewById(R.id.layout_trend_empty);
        toggleGroupDimension = view.findViewById(R.id.toggle_group_dimension);
        layoutDailyPicker = view.findViewById(R.id.layout_daily_picker);
        layoutMonthlyPicker = view.findViewById(R.id.layout_monthly_picker);
        tvSelectedDate = view.findViewById(R.id.tv_selected_date);
        spinnerYear = view.findViewById(R.id.spinner_year);
        spinnerMonth = view.findViewById(R.id.spinner_month);
        tvTotalIncome = view.findViewById(R.id.tv_total_income);
        tvTotalExpense = view.findViewById(R.id.tv_total_expense);
        cardComparison = view.findViewById(R.id.card_comparison);
        tvMomValue = view.findViewById(R.id.tv_mom_value);
        progressBudget = view.findViewById(R.id.progress_budget);
        tvBudgetStatus = view.findViewById(R.id.tv_budget_status);
        tvBudgetPercent = view.findViewById(R.id.tv_budget_percent);
        cardAdvice = view.findViewById(R.id.card_advice);
        tvAdviceContent = view.findViewById(R.id.tv_advice_content);
        cardExpected = view.findViewById(R.id.card_expected);
        containerExpected = view.findViewById(R.id.container_expected);
        layoutSkeleton = view.findViewById(R.id.layout_skeleton);
        layoutError = view.findViewById(R.id.layout_error);
        layoutContent = view.findViewById(R.id.layout_content);
        tvErrorMsg = view.findViewById(R.id.tv_error_msg);
        btnRetry = view.findViewById(R.id.btn_retry);

        setupCharts();
        setupRefresh();
        setupToggle();
        setupPickers();
        setupRetry();
        observeViewModel();
    }

    private void setupRetry() {
        if (btnRetry != null) {
            btnRetry.setOnClickListener(v -> viewModel.refresh());
        }
    }

    private void setupRefresh() {
        if (swipeRefreshLayout == null) return;
        swipeRefreshLayout.setColorSchemeResources(R.color.primary_color);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.refresh();
            DataRefreshBus.notifyChanged();
        });
    }

    private void setupToggle() {
        if (toggleGroupDimension != null) {
            toggleGroupDimension.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (isChecked) {
                    if (checkedId == R.id.btn_daily) {
                        viewModel.setDimension(ReportViewModel.Dimension.DAILY);
                        layoutDailyPicker.setVisibility(View.VISIBLE);
                        layoutMonthlyPicker.setVisibility(View.GONE);
                        if (cardComparison != null) cardComparison.setVisibility(View.GONE);
                    } else if (checkedId == R.id.btn_monthly) {
                        viewModel.setDimension(ReportViewModel.Dimension.MONTHLY);
                        layoutDailyPicker.setVisibility(View.GONE);
                        layoutMonthlyPicker.setVisibility(View.VISIBLE);
                        if (cardComparison != null) cardComparison.setVisibility(View.VISIBLE);
                    }
                }
            });
        }
    }

    private void setupCharts() {
        setupPieChart();
        setupLineChart();
    }

    private void setupPieChart() {
        if (pieChart == null) return;
        int onSurface = MaterialColors.getColor(pieChart, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = MaterialColors.getColor(pieChart, com.google.android.material.R.attr.colorOnSurfaceVariant);

        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(55f); // 增大孔径，呈现环状效果
        pieChart.setTransparentCircleRadius(60f);
        pieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        
        pieChart.setCenterText("总支出\n¥0.00");
        pieChart.setCenterTextSize(16f);
        pieChart.setCenterTextColor(onSurface);
        
        pieChart.setEntryLabelColor(onSurface);
        pieChart.setEntryLabelTextSize(11f);
        pieChart.setDrawEntryLabels(false); // 不在切片内部显示分类名称
        
        // 关键：增大 ExtraOffsets，为外部引线和标签留出足够的显示空间，避免被裁剪
        pieChart.setExtraOffsets(35f, 15f, 35f, 15f); 
        
        // 避免重叠：设置扇区最小角度
        pieChart.setMinAngleForSlices(12f);

        Description desc = new Description();
        desc.setEnabled(false);
        pieChart.setDescription(desc);

        Legend legend = pieChart.getLegend();
        legend.setEnabled(true);
        legend.setTextColor(onSurface);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setWordWrapEnabled(true);
        legend.setDrawInside(false);
        legend.setYOffset(15f);
        legend.setTextSize(12f);
    }

    private void setupLineChart() {
        if (lineChart == null) return;
        int onSurface = MaterialColors.getColor(lineChart, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = MaterialColors.getColor(lineChart, com.google.android.material.R.attr.colorOnSurfaceVariant);

        lineChart.setDrawGridBackground(false);
        lineChart.setDrawBorders(false);
        lineChart.setDragEnabled(false);
        lineChart.setScaleEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setNoDataText("暂无趋势数据");
        lineChart.setNoDataTextColor(onSurfaceVariant);

        Description desc = new Description();
        desc.setEnabled(false);
        lineChart.setDescription(desc);

        Legend legend = lineChart.getLegend();
        legend.setEnabled(true);
        legend.setTextColor(onSurface);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(onSurfaceVariant);

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getAxisLeft().setTextColor(onSurfaceVariant);
        lineChart.getAxisLeft().setDrawGridLines(true);
        lineChart.getAxisLeft().setGridColor(ContextCompat.getColor(requireContext(), R.color.border_color));
        lineChart.getAxisLeft().setAxisMinimum(0f);
    }

    private void setupPickers() {
        tvSelectedDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            try {
                String current = tvSelectedDate.getText().toString();
                Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).parse(current);
                if (d != null) cal.setTime(d);
            } catch (Exception ignored) {}
            
            new android.app.DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.CHINA, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                viewModel.setDate(date);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        List<Integer> years = new ArrayList<>();
        for (int i = currentYear - 5; i <= currentYear; i++) years.add(i);
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, years);
        spinnerYear.setAdapter(yearAdapter);
        spinnerYear.setSelection(years.indexOf(currentYear));

        List<Integer> months = new ArrayList<>();
        for (int i = 1; i <= 12; i++) months.add(i);
        ArrayAdapter<Integer> monthAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, months);
        spinnerMonth.setAdapter(monthAdapter);
        spinnerMonth.setSelection(cal.get(Calendar.MONTH));

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int year = (Integer) spinnerYear.getSelectedItem();
                int month = (Integer) spinnerMonth.getSelectedItem();
                viewModel.setYearMonth(year, month);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerYear.setOnItemSelectedListener(listener);
        spinnerMonth.setOnItemSelectedListener(listener);
    }

    private void observeViewModel() {
        viewModel.getCategoryExpenses().observe(getViewLifecycleOwner(), this::renderPieChart);
        viewModel.getTrendData().observe(getViewLifecycleOwner(), this::renderLineChart);
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), date -> tvSelectedDate.setText(date));
        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), val -> tvTotalIncome.setText(String.format(Locale.CHINA, "¥%.2f", val)));
        viewModel.getTotalExpense().observe(getViewLifecycleOwner(), val -> tvTotalExpense.setText(String.format(Locale.CHINA, "¥%.2f", val)));
        viewModel.getMomValue().observe(getViewLifecycleOwner(), val -> tvMomValue.setText(val));
        viewModel.getCurrentBudget().observe(getViewLifecycleOwner(), this::renderBudget);
        viewModel.getFinancialAdvice().observe(getViewLifecycleOwner(), this::renderAdvice);
        viewModel.getExpectedExpenses().observe(getViewLifecycleOwner(), this::renderExpectedExpenses);
        
        viewModel.loading.observe(getViewLifecycleOwner(), loading -> {
            boolean isLoading = loading != null && loading;
            if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing() && !isLoading) {
                swipeRefreshLayout.setRefreshing(false);
            }
            updateUiState(isLoading, viewModel.error.getValue() != null);
        });

        viewModel.error.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.trim().isEmpty() && isAdded()) {
                if (tvErrorMsg != null) tvErrorMsg.setText(msg);
                updateUiState(false, true);
            }
        });
    }

    private void updateUiState(boolean isLoading, boolean hasError) {
        if (isLoading) {
            if (layoutSkeleton != null) layoutSkeleton.setVisibility(View.VISIBLE);
            if (layoutError != null) layoutError.setVisibility(View.GONE);
            if (layoutContent != null) layoutContent.setVisibility(View.GONE);
        } else if (hasError) {
            if (layoutSkeleton != null) layoutSkeleton.setVisibility(View.GONE);
            if (layoutError != null) layoutError.setVisibility(View.VISIBLE);
            if (layoutContent != null) layoutContent.setVisibility(View.GONE);
        } else {
            if (layoutSkeleton != null) layoutSkeleton.setVisibility(View.GONE);
            if (layoutError != null) layoutError.setVisibility(View.GONE);
            if (layoutContent != null) layoutContent.setVisibility(View.VISIBLE);
        }
    }

    private void renderAdvice(FinancialAdvice advice) {
        if (cardAdvice == null || tvAdviceContent == null) return;
        if (advice != null && advice.getContent() != null && !advice.getContent().isEmpty()) {
            cardAdvice.setVisibility(View.VISIBLE);
            tvAdviceContent.setText(advice.getContent());
        } else {
            cardAdvice.setVisibility(View.GONE);
        }
    }

    private void renderBudget(com.example.greenfinance.data.model.Budget budget) {
        if (progressBudget == null || tvBudgetStatus == null || tvBudgetPercent == null) return;
        
        double expense = viewModel.getTotalExpense().getValue() != null ? viewModel.getTotalExpense().getValue() : 0.0;
        double budgetAmount = (budget != null && budget.getAmount() != null) ? budget.getAmount() : 0.0;
        
        if (budgetAmount > 0) {
            int percent = (int) (expense * 100 / budgetAmount);
            progressBudget.setProgress(Math.min(percent, 100));
            tvBudgetStatus.setText(String.format(Locale.CHINA, "本月支出 ¥%.2f / 预算 ¥%.2f", expense, budgetAmount));
            tvBudgetPercent.setText(percent + "%");
            
            if (percent >= 100) {
                progressBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.expense_color));
            } else if (percent >= 80) {
                progressBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.warning_color));
            } else {
                progressBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.primary_color));
            }
        } else {
            progressBudget.setProgress(0);
            tvBudgetStatus.setText(String.format(Locale.CHINA, "本月支出 ¥%.2f / 未设置预算", expense));
            tvBudgetPercent.setText("0%");
        }
    }

    private void renderExpectedExpenses(List<ExpectedExpense> expenses) {
        if (cardExpected == null || containerExpected == null) return;
        if (expenses != null && !expenses.isEmpty()) {
            cardExpected.setVisibility(View.VISIBLE);
            containerExpected.removeAllViews();
            for (ExpectedExpense expense : expenses) {
                View itemView = LayoutInflater.from(getContext()).inflate(R.layout.view_detail_item, containerExpected, false);
                TextView tvLabel = itemView.findViewById(R.id.tv_label);
                TextView tvValue = itemView.findViewById(R.id.tv_value);
                
                String merchant = expense.getMerchant() != null ? expense.getMerchant() : "未知商户";
                String amount = String.format(Locale.CHINA, "¥%.2f", expense.getAmount());
                tvLabel.setText(merchant);
                tvValue.setText(amount);
                tvValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.expense_color));
                
                containerExpected.addView(itemView);
            }
        } else {
            cardExpected.setVisibility(View.GONE);
        }
    }

    private void renderPieChart(List<CategoryExpense> data) {
        if (pieChart == null || layoutPieEmpty == null) return;
        if (data == null || data.isEmpty()) {
            layoutPieEmpty.setVisibility(View.VISIBLE);
            pieChart.setVisibility(View.GONE);
            pieChart.clear();
            pieChart.invalidate();
            return;
        }
        
        double total = 0;
        List<PieEntry> entries = new ArrayList<>();
        for (CategoryExpense item : data) {
            if (item == null || item.getAmount() == null || item.getAmount() <= 0) continue;
            entries.add(new PieEntry(item.getAmount().floatValue(), item.getCategoryName() != null ? item.getCategoryName() : ""));
            total += item.getAmount();
        }
        
        if (entries.isEmpty()) {
            layoutPieEmpty.setVisibility(View.VISIBLE);
            pieChart.setVisibility(View.GONE);
            pieChart.clear();
            pieChart.invalidate();
            return;
        }
        
        layoutPieEmpty.setVisibility(View.GONE);
        pieChart.setVisibility(View.VISIBLE);
        
        // 更新中心文字显示总支出
        pieChart.setCenterText(String.format(Locale.CHINA, "总支出\n¥%.2f", total));
        
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(new int[]{
                R.color.chart_color_1, R.color.chart_color_2, R.color.chart_color_3, R.color.chart_color_4,
                R.color.chart_color_5, R.color.chart_color_6, R.color.chart_color_7, R.color.chart_color_8
        }, requireContext());
        
        dataSet.setSliceSpace(2f); 
        dataSet.setSelectionShift(12f); // 选中时稍微偏移，更有层次感
        
        // 数值和分类标签全部显示在外部，并启用引线标注
        dataSet.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        
        // 关键配置：引线样式
        dataSet.setValueLinePart1OffsetPercentage(80.f); // 起点偏移，靠近边缘
        dataSet.setValueLinePart1Length(0.35f); // 第一段长度
        dataSet.setValueLinePart2Length(0.45f); // 第二段长度，保持紧凑
        dataSet.setUsingSliceColorAsValueLineColor(true); // 引线颜色与扇区同步，提升视觉连贯性
        dataSet.setValueLineVariableLength(true); // 根据扇区大小自动调节引线长度
        dataSet.setValueLineWidth(1.5f); // 增加引线宽度，更易识别
        
        PieData pieData = new PieData(dataSet);
        // 自定义数值格式：显示“分类 百分比%”，并在外部通过引线展示
        pieData.setValueFormatter(new ValueFormatter() {
            @Override
            public String getPieLabel(float value, PieEntry entry) {
                if (entry == null) return "";
                // 如果占比太小（小于 1%），则不显示文字以防拥挤，用户可通过点击查看详情
                if (value < 1.0f) return "";
                return entry.getLabel() + " " + String.format(Locale.CHINA, "%.1f%%", value);
            }
        });
        pieData.setValueTextSize(10.5f); // 减小字体，适应手机端紧凑布局
        pieData.setValueTextColor(MaterialColors.getColor(pieChart, com.google.android.material.R.attr.colorOnSurface));
        
        pieChart.setData(pieData);
        // 增加动态入场动画效果，提升体验感
        pieChart.animateY(1200, com.github.mikephil.charting.animation.Easing.EaseInOutQuad);
        pieChart.invalidate();
    }

    private void renderLineChart(List<DailyExpense> data) {
        if (lineChart == null || layoutTrendEmpty == null) return;
        if (data == null || data.isEmpty()) {
            layoutTrendEmpty.setVisibility(View.VISIBLE);
            lineChart.setVisibility(View.GONE);
            lineChart.clear();
            lineChart.invalidate();
            return;
        }
        layoutTrendEmpty.setVisibility(View.GONE);
        lineChart.setVisibility(View.VISIBLE);

        List<String> labels = new ArrayList<>();
        List<Double> incomes = new ArrayList<>();
        List<Double> expenses = new ArrayList<>();

        float maxVal = 0f;
        for (int i = 0; i < data.size(); i++) {
            DailyExpense item = data.get(i);
            float inc = item.getIncome().floatValue();
            float exp = item.getExpense().floatValue();
            incomes.add((double) inc);
            expenses.add((double) exp);
            
            maxVal = Math.max(maxVal, Math.max(inc, exp));
            
            String raw = item.getDate();
            String label = raw != null && raw.length() >= 10 ? raw.substring(5, 10) : (raw != null ? raw : "");
            labels.add(label);
        }

        TrendMarkerView marker = new TrendMarkerView(requireContext(), labels, incomes, expenses);
        lineChart.setMarker(marker);

        List<Entry> incomeEntries = new ArrayList<>();
        List<Entry> expenseEntries = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            incomeEntries.add(new Entry(i, incomes.get(i).floatValue()));
            expenseEntries.add(new Entry(i, expenses.get(i).floatValue()));
        }

        LineDataSet incomeDataSet = new LineDataSet(incomeEntries, "收入");
        incomeDataSet.setColor(ContextCompat.getColor(requireContext(), R.color.income_color));
        incomeDataSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.income_color));
        incomeDataSet.setLineWidth(2f);
        incomeDataSet.setCircleRadius(4f);
        incomeDataSet.setDrawCircleHole(false);
        incomeDataSet.setDrawFilled(true);
        incomeDataSet.setFillColor(ContextCompat.getColor(requireContext(), R.color.income_color));
        incomeDataSet.setFillAlpha(30);

        LineDataSet expenseDataSet = new LineDataSet(expenseEntries, "支出");
        expenseDataSet.setColor(ContextCompat.getColor(requireContext(), R.color.expense_color));
        expenseDataSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.expense_color));
        expenseDataSet.setLineWidth(2f);
        expenseDataSet.setCircleRadius(4f);
        expenseDataSet.setDrawCircleHole(false);
        expenseDataSet.setDrawFilled(true);
        expenseDataSet.setFillColor(ContextCompat.getColor(requireContext(), R.color.expense_color));
        expenseDataSet.setFillAlpha(30);

        List<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(incomeDataSet);
        dataSets.add(expenseDataSet);

        LineData lineData = new LineData(dataSets);
        lineData.setDrawValues(false);
        lineChart.setData(lineData);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                int i = (int) value;
                return (i >= 0 && i < labels.size()) ? labels.get(i) : "";
            }
        });
        
        if (data.size() > 10) {
            xAxis.setLabelCount(5, false);
        } else {
            xAxis.setLabelCount(data.size(), true);
        }

        lineChart.getAxisLeft().setAxisMaximum(maxVal * 1.1f);
        lineChart.animateX(500);
        lineChart.invalidate();
    }
}