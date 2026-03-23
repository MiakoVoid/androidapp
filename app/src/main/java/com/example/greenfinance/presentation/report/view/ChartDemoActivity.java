package com.example.greenfinance.presentation.report.view;

import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greenfinance.R;
import com.example.greenfinance.data.model.CategoryExpense;
import java.util.ArrayList;
import java.util.List;

public class ChartDemoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart_demo);

        ModernRingChart chart = findViewById(R.id.demo_chart);
        
        // 构造包含极小数据占比的测试集
        List<CategoryExpense> data = new ArrayList<>();
        
        CategoryExpense e1 = new CategoryExpense();
        e1.setCategoryName("餐饮");
        e1.setAmount(5000.0);
        e1.setPercentage("70.0%");
        data.add(e1);

        CategoryExpense e2 = new CategoryExpense();
        e2.setCategoryName("购物");
        e2.setAmount(1500.0);
        e2.setPercentage("25.0%");
        data.add(e2);

        // 极小扇区测试 1 (<2%)
        CategoryExpense e3 = new CategoryExpense();
        e3.setCategoryName("其他");
        e3.setAmount(100.0);
        e3.setPercentage("1.5%");
        data.add(e3);

        // 极小扇区测试 2 (<2%)
        CategoryExpense e4 = new CategoryExpense();
        e4.setCategoryName("交通");
        e4.setAmount(80.0);
        e4.setPercentage("1.2%");
        data.add(e4);

        // 极小扇区测试 3 (<5% 但 >2%)
        CategoryExpense e5 = new CategoryExpense();
        e5.setCategoryName("娱乐");
        e5.setAmount(150.0);
        e5.setPercentage("2.3%");
        data.add(e5);

        chart.setData(data, "¥6830.00");
    }
}
