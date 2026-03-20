package com.example.greenfinance.presentation.report.view;

import android.content.Context;
import android.widget.TextView;

import com.example.greenfinance.R;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;

import java.util.List;

public class TrendMarkerView extends MarkerView {

    private final TextView tvTitle;
    private final TextView tvIncome;
    private final TextView tvExpense;
    private final List<String> labels;
    private final List<Double> incomes;
    private final List<Double> expenses;

    public TrendMarkerView(Context context, List<String> labels, List<Double> incomes, List<Double> expenses) {
        super(context, R.layout.view_trend_marker);
        this.labels = labels;
        this.incomes = incomes;
        this.expenses = expenses;
        tvTitle = findViewById(R.id.tv_marker_title);
        tvIncome = findViewById(R.id.tv_marker_income);
        tvExpense = findViewById(R.id.tv_marker_expense);
    }

    @Override
    public void refreshContent(Entry e, Highlight highlight) {
        int index = e != null ? (int) e.getX() : -1;
        String title = "-";
        Double income = null;
        Double expense = null;
        if (index >= 0 && labels != null && index < labels.size()) {
            title = labels.get(index);
        }
        if (index >= 0 && incomes != null && index < incomes.size()) {
            income = incomes.get(index);
        }
        if (index >= 0 && expenses != null && index < expenses.size()) {
            expense = expenses.get(index);
        }

        tvTitle.setText(title != null ? title : "-");
        tvIncome.setText("收入  " + formatMoney(income));
        tvExpense.setText("支出  " + formatMoney(expense));

        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        return new MPPointF(-(getWidth() / 2f), -getHeight());
    }

    private String formatMoney(Double value) {
        if (value == null) {
            return "¥0.00";
        }
        return String.format(java.util.Locale.CHINA, "¥%.2f", value);
    }
}

