package com.example.greenfinance.presentation.calendar.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Modern Calendar Adapter with Animations and Visual Styles
 */
public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.DayViewHolder> {

    private List<Calendar> days = new ArrayList<>();
    private Calendar selectedDate;
    private Context context;
    private OnDateClickListener listener;
    private boolean isWeekMode = false;
    private java.util.Set<String> billDates = new java.util.HashSet<>();
    private java.text.SimpleDateFormat daySdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.CHINA);

    public CalendarAdapter(Context context, OnDateClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.selectedDate = Calendar.getInstance();
    }

    public void setDays(List<Calendar> days) {
        this.days = days;
        notifyDataSetChanged();
    }
    
    public void setSelectedDate(Calendar date) {
        if (date == null) return;
        this.selectedDate = (Calendar) date.clone();
        notifyDataSetChanged();
    }

    public void setBillDates(java.util.Set<String> billDates) {
        if (billDates != null) {
            this.billDates = billDates;
            notifyDataSetChanged();
        }
    }

    public void setWeekMode(boolean weekMode) {
        if (this.isWeekMode != weekMode) {
            this.isWeekMode = weekMode;
            notifyDataSetChanged();
        }
    }

    public boolean isWeekMode() {
        return isWeekMode;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        if (isWeekMode) {
            // In week mode, we find the row containing selectedDate and show only that row
            List<Calendar> weekDays = getWeekOfSelectedDate();
            holder.bind(position < weekDays.size() ? weekDays.get(position) : null);
        } else {
            // In month mode, we show all days in the current month list
            holder.bind(position < days.size() ? days.get(position) : null);
        }
    }

    @Override
    public int getItemCount() {
        return isWeekMode ? 7 : days.size();
    }

    public int getSelectedRowIndex() {
        if (selectedDate == null || days == null || days.isEmpty()) return 0;
        for (int i = 0; i < days.size(); i++) {
            Calendar day = days.get(i);
            if (day != null && isSameDay(day, selectedDate)) {
                return i / 7;
            }
        }
        return 0;
    }

    private List<Calendar> getWeekOfSelectedDate() {
        List<Calendar> week = new ArrayList<>();
        if (selectedDate == null) return week;
        
        Calendar cal = (Calendar) selectedDate.clone();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        
        for (int i = 0; i < 7; i++) {
            week.add((Calendar) cal.clone());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return week;
    }

    class DayViewHolder extends RecyclerView.ViewHolder {
        TextView tvDay;
        View viewBackground;
        View viewCurrentBorder;
        View viewDot;
        View container;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.layout_day_container);
            tvDay = itemView.findViewById(R.id.tv_day);
            viewBackground = itemView.findViewById(R.id.view_background);
            viewCurrentBorder = itemView.findViewById(R.id.view_current_border);
            viewDot = itemView.findViewById(R.id.view_dot);
        }

        public void bind(Calendar day) {
            // Reset Animation state
            container.setScaleX(1f);
            container.setScaleY(1f);
            
            if (day == null) {
                tvDay.setText("");
                viewBackground.setBackgroundTintList(null);
                viewCurrentBorder.setVisibility(View.GONE);
                viewDot.setVisibility(View.GONE);
                itemView.setOnClickListener(null);
                return;
            }

            int dayOfMonth = day.get(Calendar.DAY_OF_MONTH);
            tvDay.setText(String.valueOf(dayOfMonth));

            boolean isSelected = isSameDay(day, selectedDate);
            boolean isToday = isSameDay(day, Calendar.getInstance());
            int dayOfWeek = day.get(Calendar.DAY_OF_WEEK);
            boolean isWeekend = (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY);

            int primaryColor = MaterialColors.getColor(context, com.google.android.material.R.attr.colorPrimary, Color.GREEN);
            int onSurface = MaterialColors.getColor(context, com.google.android.material.R.attr.colorOnSurface, Color.BLACK);
            int onPrimary = MaterialColors.getColor(context, com.google.android.material.R.attr.colorOnPrimary, Color.WHITE);
            int errorColor = MaterialColors.getColor(context, com.google.android.material.R.attr.colorError, Color.RED);

            // 1. Selection State
            if (isSelected) {
                viewBackground.setBackgroundResource(R.drawable.circle_background);
                viewBackground.setBackgroundTintList(android.content.res.ColorStateList.valueOf(primaryColor));
                tvDay.setTextColor(onPrimary);
                viewDot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(onPrimary));
                
                // Animate selection with a bounce effect
                container.animate()
                        .scaleX(1.1f)
                        .scaleY(1.1f)
                        .setDuration(200)
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .start();
            } else {
                // Not Selected
                viewBackground.setBackgroundResource(0);
                viewBackground.setBackgroundTintList(null);
                viewDot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(primaryColor));
                
                // Weekend Color
                if (isWeekend) {
                    tvDay.setTextColor(errorColor);
                } else {
                    tvDay.setTextColor(onSurface);
                }
            }

            // 2. Current Date Style (Border)
            if (isToday) {
                viewCurrentBorder.setVisibility(View.VISIBLE);
                viewCurrentBorder.setBackgroundTintList(android.content.res.ColorStateList.valueOf(primaryColor));
                if (!isSelected) {
                    tvDay.setTextColor(primaryColor);
                }
            } else {
                viewCurrentBorder.setVisibility(View.GONE);
            }

            // 3. Dot Visibility
            String dateKey = daySdf.format(day.getTime());
            if (billDates.contains(dateKey)) {
                viewDot.setVisibility(View.VISIBLE);
            } else {
                viewDot.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDateClick(day);
                }
            });
        }
    }
    
    private boolean isSameDay(Calendar c1, Calendar c2) {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
               c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH) &&
               c1.get(Calendar.DAY_OF_MONTH) == c2.get(Calendar.DAY_OF_MONTH);
    }

    public interface OnDateClickListener {
        void onDateClick(Calendar date);
    }
}
