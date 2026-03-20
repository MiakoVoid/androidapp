package com.example.greenfinance.presentation.calendar.util;

public class CalendarPanelGestureDecider {
    public static boolean shouldExpand(float dragDyPx, float velocityYPxPerSec) {
        return dragDyPx >= 40f && velocityYPxPerSec >= 300f;
    }

    public static boolean shouldCollapse(float dragDyPx) {
        return Math.abs(dragDyPx) >= 40f;
    }
}

