package com.example.greenfinance.presentation.home.view;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.greenfinance.R;
import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.repository.repositoryImpl.BillRepositoryImpl;
import com.example.greenfinance.databinding.FragmentHomeBinding;
import com.example.greenfinance.presentation.auth.view.LoginActivity;
import com.example.greenfinance.presentation.bill.view.BillDetailActivity;
import com.example.greenfinance.presentation.common.analytics.AnalyticsTracker;
import com.example.greenfinance.presentation.home.adapter.HomeAdapter;
import com.example.greenfinance.presentation.home.viewmodel.HomeViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class HomeFragment extends Fragment implements HomeAdapter.OnHeaderButtonClickListener, HomeAdapter.OnBillClickListener {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private HomeAdapter homeAdapter;
    private BillRepositoryImpl billRepository;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        billRepository = BillRepositoryImpl.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 检查用户是否已登录，如果未登录则跳转到登录页面
        if (isUserLoggedIn()) {
            redirectToLogin();
            // 返回一个空视图，因为我们将跳转到登录页面
            return new View(requireContext());
        }

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 如果用户未登录，则不执行后续操作
        if (isUserLoggedIn()) {
            return;
        }

        // 初始化ViewModel
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // 将ViewModel绑定到布局
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setViewModel(viewModel);

        // 初始化适配器
        initAdapter();

        // 初始化视图
        initViews();

        // 设置监听器
        setupListeners();
        
        // 设置工具栏菜单
        setupToolbarMenu();
        
        // 观察头部数据变化
        observeHeaderData();
        
        // 观察是否有账单数据
        observeHasBills();
        
        // 加载真实账单数据
        loadRealBillData();

        // 埋点：首页曝光
        AnalyticsTracker.trackEvent("home_screen_view");
    }

    private boolean isUserLoggedIn() {
        return SecurePreferences.getToken() == null || SecurePreferences.isTokenExpired();
    }

    private void redirectToLogin() {
        // 使用requireActivity()替代getActivity()
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void initViews() {
        // 初始化刷新布局
        binding.swipeRefresh.setOnRefreshListener(() -> {
            if (viewModel != null) {
                // 埋点：下拉刷新
                AnalyticsTracker.trackEvent("home_refresh_pull");
                viewModel.refresh();
            }
        });
        
        // 设置刷新指示器颜色
        binding.swipeRefresh.setColorSchemeResources(
                com.example.greenfinance.R.color.primary_color,
                android.R.color.holo_blue_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );
    }

    private void setupListeners() {
        // 重试按钮点击事件已经在 XML 中通过 DataBinding 绑定到 viewModel.refresh()
    }

    private void setupToolbarMenu() {
        binding.toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_search) {
                setupSearchView(item);
                return true;
            } else if (itemId == R.id.action_batch_delete) {
                enterSelectionMode();
                return true;
            } else if (itemId == R.id.action_delete_selected) {
                deleteSelectedBills();
                return true;
            } else if (itemId == R.id.action_cancel_selection) {
                exitSelectionMode();
                return true;
            } else if (itemId == R.id.action_help) {
                showHelpDialog();
                return true;
            }
            return false;
        });
    }

    private void setupSearchView(MenuItem searchItem) {
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView == null) return;

        searchView.setQueryHint("搜索商户、金额、备注...");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.setSearchQuery(query);
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                viewModel.setSearchQuery(newText);
                return true;
            }
        });

        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                viewModel.setSearchQuery("");
                return true;
            }
        });
    }

    private void enterSelectionMode() {
        homeAdapter.setSelectionMode(true);
        updateMenuVisibility(true);
    }

    private void exitSelectionMode() {
        homeAdapter.setSelectionMode(false);
        updateMenuVisibility(false);
    }

    private void updateMenuVisibility(boolean selectionMode) {
        Menu menu = binding.toolbar.getMenu();
        menu.findItem(R.id.action_search).setVisible(!selectionMode);
        menu.findItem(R.id.action_batch_delete).setVisible(!selectionMode);
        menu.findItem(R.id.action_help).setVisible(!selectionMode);
        menu.findItem(R.id.action_delete_selected).setVisible(selectionMode);
        menu.findItem(R.id.action_cancel_selection).setVisible(selectionMode);
    }

    private void deleteSelectedBills() {
        List<Long> selectedIds = homeAdapter.getSelectedIds();
        if (selectedIds.isEmpty()) {
            return;
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("确认删除")
                .setMessage("确定要删除选中的 " + selectedIds.size() + " 条账单吗？此操作不可撤销。")
                .setPositiveButton("删除", (dialog, which) -> {
                    viewModel.deleteBills(selectedIds).observe(getViewLifecycleOwner(), response -> {
                        if (response != null && response.isSuccess()) {
                            exitSelectionMode();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showHelpDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("使用帮助")
                .setMessage("1. 账单列表：点击查看详情，长按进入批量删除模式。\n" +
                           "2. 搜索功能：点击搜索图标可按商户、金额或备注查找账单。\n" +
                           "3. 记账：点击底部中央按钮或通过手势快捷记账。")
                .setPositiveButton("知道了", null)
                .show();
    }

    @Override
    public void onBillClick(Bill bill) {
        if (homeAdapter.isSelectionMode()) {
            homeAdapter.toggleSelection(bill.getId());
        } else {
            Intent intent = new Intent(requireActivity(), BillDetailActivity.class);
            intent.putExtra("id", bill.getId());
            startActivity(intent);
        }
    }

    @Override
    public void onBillLongClick(Bill bill) {
        if (!homeAdapter.isSelectionMode()) {
            enterSelectionMode();
            homeAdapter.toggleSelection(bill.getId());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void initAdapter() {
        homeAdapter = new HomeAdapter(this, this);
        binding.rvHomeContent.setAdapter(homeAdapter);
        binding.rvHomeContent.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        // 观察账单列表数据
        viewModel.billItems.observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                homeAdapter.setItems(items);
            }
        });
        
        // 观察加载状态
        viewModel.isRefreshing().observe(getViewLifecycleOwner(), refreshing -> {
            if (binding != null && binding.swipeRefresh != null) {
                binding.swipeRefresh.setRefreshing(refreshing != null && refreshing);
            }
        });
    }

    /**
     * 观察头部数据变化
     */
    private void observeHeaderData() {
        // 观察今日支出
        if (viewModel.getTodayExpense() != null) {
            viewModel.getTodayExpense().observe(getViewLifecycleOwner(), todayExpense -> {
                if (todayExpense != null) {
                    updateHeaderData();
                }
            });
        }
        
        // 观察本月支出
        if (viewModel.getMonthExpense() != null) {
            viewModel.getMonthExpense().observe(getViewLifecycleOwner(), monthExpense -> {
                if (monthExpense != null) {
                    updateHeaderData();
                }
            });
        }
        
        // 观察本月收入
        if (viewModel.getMonthIncome() != null) {
            viewModel.getMonthIncome().observe(getViewLifecycleOwner(), monthIncome -> {
                if (monthIncome != null) {
                    updateHeaderData();
                }
            });
        }
        
        // 观察预算进度
        if (viewModel.getBudgetProgress() != null) {
            viewModel.getBudgetProgress().observe(getViewLifecycleOwner(), budgetProgress -> {
                if (budgetProgress != null) {
                    updateHeaderData();
                }
            });
        }
        
        // 观察预算使用情况
        if (viewModel.getBudgetUsageText() != null) {
            viewModel.getBudgetUsageText().observe(getViewLifecycleOwner(), budgetUsageText -> {
                if (budgetUsageText != null) {
                    updateHeaderData();
                }
            });
        }
        
        // 观察是否有预算
        if (viewModel.getHasBudget() != null) {
            viewModel.getHasBudget().observe(getViewLifecycleOwner(), hasBudget -> {
                // 可以根据是否有预算进行额外的UI处理
                updateHeaderData();
            });
        }
    }
    
    /**
     * 观察是否有账单数据
     */
    private void observeHasBills() {
        if (viewModel.getHasBills() != null) {
            viewModel.getHasBills().observe(getViewLifecycleOwner(), hasBills -> {
                if (homeAdapter != null) {
                    homeAdapter.setHasBills(hasBills != null ? hasBills : false);
                }
            });
        }
    }
    
    /**
     * 更新头部数据
     */
    private void updateHeaderData() {
        String todayExpense = viewModel.getTodayExpense() != null && viewModel.getTodayExpense().getValue() != null ? 
                viewModel.getTodayExpense().getValue() : "¥0.00";
        String monthExpense = viewModel.getMonthExpense() != null && viewModel.getMonthExpense().getValue() != null ? 
                viewModel.getMonthExpense().getValue() : "¥0.00";
        String monthIncome = viewModel.getMonthIncome() != null && viewModel.getMonthIncome().getValue() != null ? 
                viewModel.getMonthIncome().getValue() : "¥0.00";
        int budgetProgressValue = viewModel.getBudgetProgress() != null && viewModel.getBudgetProgress().getValue() != null ? 
                viewModel.getBudgetProgress().getValue() : 0;
        int budgetProgressColorValue = viewModel.getBudgetProgressColor() != null && viewModel.getBudgetProgressColor().getValue() != null ? 
                viewModel.getBudgetProgressColor().getValue() : com.example.greenfinance.R.color.budget_sufficient;
        
        // 根据是否有预算显示不同的文本
        Boolean hasBudget = viewModel.getHasBudget() != null ? viewModel.getHasBudget().getValue() : null;
        String budgetUsageText;
        if (hasBudget != null && !hasBudget) {
            budgetUsageText = "请先设置预算";
        } else {
            budgetUsageText = viewModel.getBudgetUsageText() != null && viewModel.getBudgetUsageText().getValue() != null ? 
                    viewModel.getBudgetUsageText().getValue() : "¥0.00/¥0.00";
        }
        
        HomeAdapter.HeaderData headerData = new HomeAdapter.HeaderData(
                todayExpense, 
                monthExpense, 
                monthIncome, 
                budgetProgressValue, 
                budgetProgressColorValue,
                budgetUsageText
        );
        homeAdapter.setHeaderData(headerData);
    }

    /**
     * 加载真实账单数据
     */
    private void loadRealBillData() {
        // 调用 ViewModel 的 refresh 方法来触发数据加载
        if (viewModel != null) {
            viewModel.refresh();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private List<Bill> createSampleBills() {
        List<Bill> bills = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();

        // 创建示例账单数据
        bills.add(new Bill(1L, new BigDecimal("25.50"), "餐饮", "麦当劳",
                Date.from(now.atZone(ZoneId.systemDefault()).toInstant())));
        bills.add(new Bill(2L, new BigDecimal("18.00"), "交通", "地铁",
                Date.from(now.atZone(ZoneId.systemDefault()).toInstant())));

        // 添加昨天的账单
        LocalDateTime yesterday = now.minusDays(1);
        bills.add(new Bill(3L, new BigDecimal("89.90"), "购物", "超市购物",
                Date.from(yesterday.atZone(ZoneId.systemDefault()).toInstant())));
        bills.add(new Bill(4L, new BigDecimal("12.00"), "餐饮", "便利店",
                Date.from(yesterday.atZone(ZoneId.systemDefault()).toInstant())));

        // 添加前天的账单
        LocalDateTime twoDaysAgo = now.minusDays(2);
        bills.add(new Bill(5L, new BigDecimal("35.50"), "餐饮", "肯德基",
                Date.from(twoDaysAgo.atZone(ZoneId.systemDefault()).toInstant())));
        
        // 添加更多示例数据以测试滚动和分组
        for (int i = 6; i <= 30; i++) {
            LocalDateTime billDate = now.minusDays(i % 7); // 在最近一周内分布
            bills.add(new Bill((long)i, new BigDecimal(String.valueOf(i * 10 % 100 + 5)), 
                    "餐饮", "餐厅" + i,
                    Date.from(billDate.atZone(ZoneId.systemDefault()).toInstant())));
        }

        return bills;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 清理绑定引用，防止内存泄漏
        binding = null;
    }

    @Override
    public void onManageBudgetClick() {
        // 埋点：管理预算点击
        AnalyticsTracker.trackEvent("home_manage_budget_click");
        
        // 跳转至预计管理界面（ExpectedExpenseListActivity）
        Intent intent = new Intent(requireActivity(), com.example.greenfinance.presentation.expectedexpense.view.ExpectedExpenseListActivity.class);
        
        // 传递当前年月
        Calendar calendar = Calendar.getInstance();
        intent.putExtra("year", calendar.get(Calendar.YEAR));
        intent.putExtra("month", calendar.get(Calendar.MONTH) + 1);
        
        startActivity(intent);
    }
}