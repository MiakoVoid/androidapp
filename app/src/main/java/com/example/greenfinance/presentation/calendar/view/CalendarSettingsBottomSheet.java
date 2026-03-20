package com.example.greenfinance.presentation.calendar.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.repository.repositoryImpl.SystemConfigRepositoryImpl;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.Calendar;

public class CalendarSettingsBottomSheet extends BottomSheetDialogFragment {

    private OnSettingsChangedListener listener;
    private SystemConfigRepositoryImpl systemConfigRepository;

    public interface OnSettingsChangedListener {
        void onSettingsChanged();
    }

    public void setOnSettingsChangedListener(OnSettingsChangedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_calendar_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        systemConfigRepository = SystemConfigRepositoryImpl.getInstance();

        // Views
        TextView tvBillStartDay = view.findViewById(R.id.tv_bill_start_day);
        MaterialButtonToggleGroup toggleWeekStart = view.findViewById(R.id.toggle_week_start);

        // Init State - 隐藏账单起始日设置，只保留周起始日设置
        tvBillStartDay.setVisibility(View.GONE);
        View billStartDayRow = tvBillStartDay.getParent() instanceof View ? (View) tvBillStartDay.getParent() : tvBillStartDay;
        if (billStartDayRow != null) {
            billStartDayRow.setVisibility(View.GONE);
        }
        
        int weekStart = SecurePreferences.getWeekStartDay();
        toggleWeekStart.check(weekStart == Calendar.MONDAY ? R.id.btn_week_mon : R.id.btn_week_sun);

        // Listeners
        toggleWeekStart.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                int day = (checkedId == R.id.btn_week_mon) ? Calendar.MONDAY : Calendar.SUNDAY;
                SecurePreferences.setWeekStartDay(day);
                notifyChanged();
            }
        });

    }



    private void notifyChanged() {
        if (listener != null) {
            listener.onSettingsChanged();
        }
    }
}
