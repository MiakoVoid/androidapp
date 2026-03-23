package com.example.greenfinance.presentation.report.view;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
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
import com.example.greenfinance.presentation.report.view.ModernRingChart;
import com.example.greenfinance.presentation.report.viewmodel.ReportViewModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;

import android.view.animation.RotateAnimation;
import android.view.animation.Animation;
import android.util.TypedValue;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportFragment extends Fragment {

    private SwipeRefreshLayout swipeRefreshLayout;
    private ModernRingChart modernRingChart;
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
    private TextView tvAiAdviceContent;
    private TextView tvAdvicePlaceholder;
    private com.google.android.material.card.MaterialCardView cardAdvice;
    private View btnGetAiAdvice;
    private TextView tvBtnText;
    private ImageView ivRefreshIcon;
    private com.google.android.material.progressindicator.CircularProgressIndicator progressAiAdvice;
    private MaterialCardView cardExpected;
    private LinearLayout containerExpected;
    private FlexboxLayout layoutPieLegend;
    private View layoutSkeleton;
    private View layoutError;
    private View layoutContent;
    private TextView tvErrorMsg;
    private Button btnRetry;
    private ReportViewModel viewModel;
    private int currentAdviceIndex = 0;
    private FinancialAdvice lastAdvice;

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
        modernRingChart = view.findViewById(R.id.modern_ring_chart);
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
        cardAdvice = view.findViewById(R.id.card_ai_advice);
        tvAiAdviceContent = view.findViewById(R.id.tv_ai_advice_content);
        tvAdvicePlaceholder = view.findViewById(R.id.tv_advice_placeholder);
        btnGetAiAdvice = view.findViewById(R.id.btn_get_ai_advice);
        tvBtnText = view.findViewById(R.id.tv_btn_text);
        ivRefreshIcon = view.findViewById(R.id.iv_refresh_icon);
        progressAiAdvice = view.findViewById(R.id.progress_ai_advice);
        cardExpected = view.findViewById(R.id.card_expected);
        containerExpected = view.findViewById(R.id.container_expected);
        layoutPieLegend = view.findViewById(R.id.layout_pie_legend);
        layoutSkeleton = view.findViewById(R.id.layout_skeleton);
        layoutError = view.findViewById(R.id.layout_error);
        layoutContent = view.findViewById(R.id.layout_content);
        tvErrorMsg = view.findViewById(R.id.tv_error_msg);
        btnRetry = view.findViewById(R.id.btn_retry);

        setupCharts();
        setupRefresh();
        setupToggle();
        setupPickers();
        setupAdviceAction();
        setupRetry();
        observeViewModel();
    }

    private void setupAdviceAction() {
        if (btnGetAiAdvice != null) {
            btnGetAiAdvice.setOnClickListener(v -> {
                if (lastAdvice == null) {
                    // 第一次获取
                    viewModel.fetchFinancialAdvice();
                } else {
                    // 循环展示
                    currentAdviceIndex++;
                    List<String> advices = parseAdvices(lastAdvice);
                    if (currentAdviceIndex >= Math.min(advices.size(), 3) || currentAdviceIndex >= 3) {
                        // 第四次或超过现有建议数量，重新获取
                        currentAdviceIndex = 0;
                        viewModel.fetchFinancialAdvice();
                    } else {
                        // 展示下一条
                        renderCurrentAdvice(advices);
                    }
                }
                // 播放旋转动画
                rotateAdviceButton();
            });
        }
    }

    private void rotateAdviceButton() {
        if (ivRefreshIcon == null) return;
        RotateAnimation rotate = new RotateAnimation(0, 360,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(500);
        ivRefreshIcon.startAnimation(rotate);
    }

    private List<String> parseAdvices(FinancialAdvice advice) {
        List<String> allAdvices = new ArrayList<>();
        if (advice == null) return allAdvices;

        // 优先解析 AI 建议
        if (advice.getAiAdvice() != null && !advice.getAiAdvice().isEmpty()) {
            String[] parts = advice.getAiAdvice().split("\n");
            for (String part : parts) {
                String clean = cleanAdviceText(part);
                if (!clean.isEmpty()) allAdvices.add(clean);
            }
        }

        // 补充本地建议
        if (advice.getLocalAdvice() != null && !advice.getLocalAdvice().isEmpty()) {
            String[] parts = advice.getLocalAdvice().split("\n");
            for (String part : parts) {
                String clean = cleanAdviceText(part);
                if (!clean.isEmpty() && !allAdvices.contains(clean)) allAdvices.add(clean);
            }
        }
        return allAdvices;
    }

    private String cleanAdviceText(String text) {
        if (text == null) return "";
        // 去除开头的 1. 2. 3. 或 1、 2、 3、 或 - 或 *
        return text.trim().replaceAll("^[\\d\u4e00-\u9fa5]+[\\.、\\s:]+", "").trim()
                .replaceAll("^[\\-\\*\\s]+", "").trim();
    }

    private void renderCurrentAdvice(List<String> advices) {
        if (advices.isEmpty()) {
            tvAdvicePlaceholder.setVisibility(View.VISIBLE);
            tvAiAdviceContent.setVisibility(View.GONE);
            if (tvBtnText != null) tvBtnText.setText("获取建议");
            return;
        }

        int index = currentAdviceIndex % advices.size();
        String displayContent = advices.get(index);

        tvAdvicePlaceholder.setVisibility(View.GONE);
        tvAiAdviceContent.setVisibility(View.VISIBLE);
        tvAiAdviceContent.setText(displayContent);
        if (tvBtnText != null) tvBtnText.setText("换一条");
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
                    } else if (checkedId == R.id.btn_monthly) {
                        viewModel.setDimension(ReportViewModel.Dimension.MONTHLY);
                        layoutDailyPicker.setVisibility(View.GONE);
                        layoutMonthlyPicker.setVisibility(View.VISIBLE);
                    }
                }
            });
        }
    }

    private void setupCharts() {
        setupLineChart();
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
        viewModel.getFinancialAdvice().observe(getViewLifecycleOwner(), this::renderAdvice);
        viewModel.getExpectedExpenses().observe(getViewLifecycleOwner(), this::renderExpectedExpenses);
        
        viewModel.getAdviceLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                if (btnGetAiAdvice != null) btnGetAiAdvice.setVisibility(isLoading ? View.GONE : View.VISIBLE);
                if (progressAiAdvice != null) progressAiAdvice.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                if (isLoading) {
                    tvAdvicePlaceholder.setText("正在深度分析您的财务数据，请稍候...");
                    tvAdvicePlaceholder.setVisibility(View.VISIBLE);
                    tvAiAdviceContent.setVisibility(View.GONE);
                }
            }
        });
        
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
            // 刷新时不显示骨架屏，只在初次加载且内容为空时显示
            if (layoutSkeleton != null && (layoutContent == null || layoutContent.getVisibility() != View.VISIBLE)) {
                layoutSkeleton.setVisibility(View.VISIBLE);
                if (layoutContent != null) layoutContent.setVisibility(View.GONE);
            }
            if (layoutError != null) layoutError.setVisibility(View.GONE);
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
        if (cardAdvice == null || tvAiAdviceContent == null || tvAdvicePlaceholder == null) return;
        
        cardAdvice.setVisibility(View.VISIBLE);
        this.lastAdvice = advice;
        this.currentAdviceIndex = 0; // 拿到新数据，重置索引

        List<String> advices = parseAdvices(advice);
        renderCurrentAdvice(advices);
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
                
                String merchant = expense.getRemark() != null ? expense.getRemark() : "预计支出";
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
        if (modernRingChart == null || layoutPieEmpty == null || layoutPieLegend == null) return;
        if (data == null || data.isEmpty()) {
            layoutPieEmpty.setVisibility(View.VISIBLE);
            modernRingChart.setVisibility(View.GONE);
            layoutPieLegend.setVisibility(View.GONE);
            return;
        }
        
        double total = 0;
        for (CategoryExpense item : data) {
            if (item == null || item.getAmount() == null || item.getAmount() <= 0) continue;
            total += item.getAmount();
        }
        
        if (total <= 0) {
            layoutPieEmpty.setVisibility(View.VISIBLE);
            modernRingChart.setVisibility(View.GONE);
            layoutPieLegend.setVisibility(View.GONE);
            return;
        }
        
        layoutPieEmpty.setVisibility(View.GONE);
        modernRingChart.setVisibility(View.VISIBLE);
        layoutPieLegend.setVisibility(View.VISIBLE);
        
        modernRingChart.setData(data, String.format(Locale.CHINA, "¥%.2f", total));
        renderPieLegend(data);
    }

    private void renderPieLegend(List<CategoryExpense> data) {
        if (layoutPieLegend == null) return;
        layoutPieLegend.removeAllViews();
        
        // 仅展示前 10 个主要分类，避免列表过长
        int count = Math.min(data.size(), 10);
        int[] colors = {
            MaterialColors.getColor(modernRingChart, com.google.android.material.R.attr.colorPrimary),
            MaterialColors.getColor(modernRingChart, com.google.android.material.R.attr.colorTertiary),
            MaterialColors.getColor(modernRingChart, com.google.android.material.R.attr.colorSecondary),
            MaterialColors.getColor(modernRingChart, com.google.android.material.R.attr.colorError),
            MaterialColors.getColor(modernRingChart, com.google.android.material.R.attr.colorTertiaryContainer),
            Color.parseColor("#FF8A65"),
            Color.parseColor("#4DB6AC"),
            Color.parseColor("#7986CB"),
            Color.parseColor("#D4E157"),
            Color.parseColor("#F06292")
        };

        for (int i = 0; i < count; i++) {
            CategoryExpense item = data.get(i);
            View legendItem = LayoutInflater.from(requireContext()).inflate(R.layout.item_chart_legend, layoutPieLegend, false);
            
            // 为图例项添加间距，使其在换行排列时更美观
            FlexboxLayout.LayoutParams lp = (FlexboxLayout.LayoutParams) legendItem.getLayoutParams();
            if (lp == null) {
                lp = new FlexboxLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            int horizontalMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());
            int verticalMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics());
            lp.setMargins(horizontalMargin, verticalMargin, horizontalMargin, verticalMargin);
            legendItem.setLayoutParams(lp);

            View colorDot = legendItem.findViewById(R.id.view_color_dot);
            TextView tvName = legendItem.findViewById(R.id.tv_category_name);
            TextView tvPercent = legendItem.findViewById(R.id.tv_percentage);
            
            android.graphics.drawable.GradientDrawable dotBg = (android.graphics.drawable.GradientDrawable) 
                    ContextCompat.getDrawable(requireContext(), R.drawable.bg_circle_dot);
            if (dotBg != null) {
                dotBg.setColor(colors[i % colors.length]);
                colorDot.setBackground(dotBg);
            }
            
            tvName.setText(item.getCategoryName());
            
            // 处理百分比显示，后端返回的是 String 带有 %
            String percentageText = item.getPercentage();
            if (percentageText == null || percentageText.isEmpty()) {
                percentageText = "0.0%";
            }
            tvPercent.setText(percentageText);
            
            layoutPieLegend.addView(legendItem);
        }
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