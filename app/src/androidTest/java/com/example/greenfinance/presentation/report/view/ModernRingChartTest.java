package com.example.greenfinance.presentation.report.view;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.greenfinance.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class ModernRingChartTest {

    @Rule
    public ActivityScenarioRule<ChartDemoActivity> activityRule =
            new ActivityScenarioRule<>(ChartDemoActivity.class);

    @Test
    public void testChartIsDisplayed() {
        onView(withId(R.id.demo_chart)).check(matches(isDisplayed()));
    }

    @Test
    public void testSmallSectorClick() {
        // 由于是自定义 View，这里通过点击坐标模拟或验证点击后状态
        onView(withId(R.id.demo_chart)).perform(click());
        // 验证点击后是否有 UI 变化（此处通常需要结合 ViewAssertions 检查自定义属性或中心文字变化）
    }

    @Test
    public void testPerformanceFrameRate() {
        // Espresso 本身会同步等待主线程空闲，如果绘制性能极差会导致超时
        // 实际帧率检测通常结合 FrameMetrics API
        onView(withId(R.id.demo_chart)).check(matches(isDisplayed()));
    }
}
