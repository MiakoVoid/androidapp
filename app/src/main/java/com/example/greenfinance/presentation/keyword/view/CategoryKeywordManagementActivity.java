package com.example.greenfinance.presentation.keyword.view;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.R;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.model.CategoryKeyword;
import com.example.greenfinance.databinding.ActivityCategoryKeywordManagementBinding;
import com.example.greenfinance.data.repository.CategoryRepository;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryRepositoryImpl;
import com.example.greenfinance.presentation.keyword.adapter.CategoryKeywordAdapter;
import com.example.greenfinance.presentation.keyword.viewmodel.CategoryKeywordViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CategoryKeywordManagementActivity extends AppCompatActivity implements CategoryKeywordAdapter.Listener {
    private ActivityCategoryKeywordManagementBinding binding;
    private CategoryKeywordViewModel viewModel;
    private CategoryKeywordAdapter adapter;
    private CategoryRepository categoryRepository;
    private final List<Category> cachedCategories = new ArrayList<>();
    private AlertDialog loadingDialog;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearchRunnable;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryKeywordManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this, new CategoryKeywordViewModel.Factory(getApplication())).get(CategoryKeywordViewModel.class);
        categoryRepository = CategoryRepositoryImpl.getInstance(getApplication());
        preloadCategories();

        setupToolbar();
        setupList();
        setupSearch();
        setupObservers();
        setupFab();

        viewModel.refresh();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setOnMenuItemClickListener(this::onMenuItemClick);
        updateSelectionUi(0);
    }

    private boolean onMenuItemClick(MenuItem item) {
        if (item.getItemId() == R.id.action_sort) {
            showSortDialog();
            return true;
        }
        if (item.getItemId() == R.id.action_select) {
            if (!adapter.isSelectionMode()) {
                adapter.setSelectionMode(true);
                showToast("请选择要删除的关键词");
                updateSelectionUi(adapter.getSelectedIds().size());
                return true;
            }
            Set<Long> ids = adapter.getSelectedIds();
            if (ids.isEmpty()) {
                adapter.setSelectionMode(false);
                updateSelectionUi(0);
                return true;
            }
            showDeleteConfirm(ids);
            return true;
        }
        return false;
    }

    private void setupList() {
        adapter = new CategoryKeywordAdapter(this);
        binding.rvKeywords.setLayoutManager(new LinearLayoutManager(this));
        binding.rvKeywords.setAdapter(adapter);
        binding.rvKeywords.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@androidx.annotation.NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0) {
                    return;
                }
                LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (lm == null) {
                    return;
                }
                int total = lm.getItemCount();
                int last = lm.findLastVisibleItemPosition();
                Boolean hasMore = viewModel.hasMore.getValue();
                Boolean paging = viewModel.paging.getValue();
                if (hasMore != null && hasMore && (paging == null || !paging) && last >= total - 4) {
                    viewModel.loadMore();
                }
            }
        });
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (pendingSearchRunnable != null) {
                    searchHandler.removeCallbacks(pendingSearchRunnable);
                }
                String q = s != null ? s.toString() : null;
                pendingSearchRunnable = () -> viewModel.setQuery(q);
                searchHandler.postDelayed(pendingSearchRunnable, 300);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> showAddDialog());
    }

    private void setupObservers() {
        viewModel.items.observe(this, list -> adapter.submitList(list));
        viewModel.empty.observe(this, empty -> binding.tvEmpty.setVisibility(empty != null && empty ? View.VISIBLE : View.GONE));
        viewModel.loading.observe(this, loading -> binding.progressLoading.setVisibility(loading != null && loading ? View.VISIBLE : View.GONE));
        viewModel.paging.observe(this, paging -> binding.progressPaging.setVisibility(paging != null && paging ? View.VISIBLE : View.GONE));
        viewModel.deleting.observe(this, deleting -> {
            if (deleting != null && deleting) {
                showLoading("正在删除...");
            } else {
                dismissLoading();
            }
        });
        viewModel.error.observe(this, msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                showToast(msg);
            }
        });
    }

    private void showLoading(String msg) {
        if (loadingDialog == null) {
            View view = getLayoutInflater().inflate(R.layout.dialog_loading, null, false);
            com.google.android.material.textview.MaterialTextView tvMsg = view.findViewById(R.id.tv_loading_msg);
            if (tvMsg != null) tvMsg.setText(msg);
            loadingDialog = new AlertDialog.Builder(this)
                    .setView(view)
                    .setCancelable(false)
                    .create();
            if (loadingDialog.getWindow() != null) {
                loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
        }
        loadingDialog.show();
    }

    private void dismissLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_category_keyword_add, null, false);
        TextInputEditText etKeyword = view.findViewById(R.id.et_keyword);
        TextInputEditText etMatchValue = view.findViewById(R.id.et_match_value);
        TextInputEditText etWeight = view.findViewById(R.id.et_weight);
        MaterialButton btnType = view.findViewById(R.id.btn_type);
        MaterialButton btnCategory = view.findViewById(R.id.btn_category);

        SelectionState state = new SelectionState();
        updateTypeButton(btnType, state.type);
        updateCategoryButton(btnCategory, state);

        btnType.setOnClickListener(v -> showTypePicker(btnType, btnCategory, state));
        btnCategory.setOnClickListener(v -> showCategoryPicker(btnCategory, state));

        new AlertDialog.Builder(this)
                .setTitle("新增关键词")
                .setView(view)
                .setPositiveButton("保存", (d, w) -> {
                    String raw = etKeyword.getText() != null ? etKeyword.getText().toString() : "";
                    String mv = etMatchValue.getText() != null ? etMatchValue.getText().toString() : "";
                    String weightStr = etWeight.getText() != null ? etWeight.getText().toString() : "50";
                    int weight = 50;
                    try {
                        weight = Integer.parseInt(weightStr);
                    } catch (NumberFormatException ignored) {}

                    viewModel.createKeyword(raw, mv, state.type, state.categoryId, state.subCategoryId, weight).observe(this, resp -> {
                        if (resp != null && resp.isSuccess()) {
                            showToast("新增成功");
                        } else {
                            showToast(resp != null && resp.getMessage() != null ? resp.getMessage() : "新增失败");
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showEditDialog(CategoryKeyword item) {
        if (item == null || item.getId() == null) {
            return;
        }
        View view = getLayoutInflater().inflate(R.layout.dialog_category_keyword_add, null, false);
        TextInputEditText etKeyword = view.findViewById(R.id.et_keyword);
        TextInputEditText etMatchValue = view.findViewById(R.id.et_match_value);
        TextInputEditText etWeight = view.findViewById(R.id.et_weight);
        MaterialButton btnType = view.findViewById(R.id.btn_type);
        MaterialButton btnCategory = view.findViewById(R.id.btn_category);

        etKeyword.setText(item.getKeyword() != null ? item.getKeyword() : "");
        etMatchValue.setText(item.getMatchValue() != null ? item.getMatchValue() : "");
        etWeight.setText(String.valueOf(item.getWeight() != null ? item.getWeight() : 50));

        SelectionState state = new SelectionState();
        state.type = item.getType() != null ? item.getType() : 3;
        state.categoryId = item.getCategoryId();
        state.subCategoryId = item.getSubCategoryId();
        state.categoryLabel = resolveCategoryLabel(state);

        updateTypeButton(btnType, state.type);
        updateCategoryButton(btnCategory, state);

        btnType.setOnClickListener(v -> showTypePicker(btnType, btnCategory, state));
        btnCategory.setOnClickListener(v -> showCategoryPicker(btnCategory, state));

        new AlertDialog.Builder(this)
                .setTitle("编辑关键词")
                .setView(view)
                .setPositiveButton("保存", (d, w) -> {
                    String raw = etKeyword.getText() != null ? etKeyword.getText().toString() : "";
                    String mv = etMatchValue.getText() != null ? etMatchValue.getText().toString() : "";
                    String weightStr = etWeight.getText() != null ? etWeight.getText().toString() : "50";
                    int weight = 50;
                    try {
                        weight = Integer.parseInt(weightStr);
                    } catch (NumberFormatException ignored) {}

                    viewModel.updateKeywordFull(
                            item.getId(),
                            raw,
                            mv,
                            state.type,
                            state.categoryId,
                            state.subCategoryId,
                            weight,
                            item.getStatus()
                    ).observe(this, resp -> {
                        if (resp != null && resp.isSuccess()) {
                            showToast("更新成功");
                        } else {
                            showToast(resp != null && resp.getMessage() != null ? resp.getMessage() : "更新失败");
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void preloadCategories() {
        categoryRepository.getCategories(1).observe(this, resp -> {
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                mergeCategories(resp.getData());
            }
        });
        categoryRepository.getCategories(2).observe(this, resp -> {
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                mergeCategories(resp.getData());
            }
        });
    }

    private void mergeCategories(List<Category> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (Category c : list) {
            if (c == null) {
                continue;
            }
            boolean exists = false;
            for (Category old : cachedCategories) {
                if (old != null && old.getId() == c.getId()) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                cachedCategories.add(c);
            }
        }
    }

    private void showTypePicker(MaterialButton btnType, MaterialButton btnCategory, SelectionState state) {
        String[] options = new String[]{"主分类关键词", "子分类关键词", "商户名关键词"};
        int current = state.type == 1 ? 0 : state.type == 2 ? 1 : 2;
        new AlertDialog.Builder(this)
                .setTitle("选择类型")
                .setSingleChoiceItems(options, current, (d, which) -> {
                    state.type = which == 0 ? 1 : which == 1 ? 2 : 3;
                    if (state.type == 3) {
                        state.categoryId = null;
                        state.subCategoryId = null;
                        state.categoryLabel = null;
                    } else if (state.type == 1) {
                        state.subCategoryId = null;
                    }
                    updateTypeButton(btnType, state.type);
                    updateCategoryButton(btnCategory, state);
                    d.dismiss();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showCategoryPicker(MaterialButton btnCategory, SelectionState state) {
        if (state.type == 3) {
            showToast("商户名关键词无需绑定分类");
            return;
        }
        if (cachedCategories.isEmpty()) {
            showToast("分类未加载完成，请稍后重试");
            return;
        }
        List<Category> list = new ArrayList<>(cachedCategories);
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Category c = list.get(i);
            String prefix = c != null && c.getType() == 2 ? "收入-" : "支出-";
            labels[i] = prefix + (c != null ? c.getName() : "");
        }
        new AlertDialog.Builder(this)
                .setTitle("选择主分类")
                .setItems(labels, (d, which) -> {
                    Category c = list.get(which);
                    if (c == null) {
                        return;
                    }
                    state.categoryId = c.getId();
                    state.subCategoryId = null;
                    state.categoryLabel = c.getName();
                    if (state.type == 2) {
                        showSubCategoryPicker(btnCategory, state, c);
                        return;
                    }
                    updateCategoryButton(btnCategory, state);
                })
                .show();
    }

    private void showSubCategoryPicker(MaterialButton btnCategory, SelectionState state, Category category) {
        List<Category.SubCategory> subs = category.getSubCategories();
        if (subs == null || subs.isEmpty()) {
            showToast("该分类暂无子分类");
            updateCategoryButton(btnCategory, state);
            return;
        }
        String[] labels = new String[subs.size()];
        for (int i = 0; i < subs.size(); i++) {
            Category.SubCategory sc = subs.get(i);
            labels[i] = sc != null ? sc.getName() : "";
        }
        new AlertDialog.Builder(this)
                .setTitle("选择子分类")
                .setItems(labels, (d, which) -> {
                    Category.SubCategory sc = subs.get(which);
                    if (sc == null) {
                        return;
                    }
                    state.subCategoryId = sc.getId();
                    state.categoryLabel = category.getName() + " > " + sc.getName();
                    updateCategoryButton(btnCategory, state);
                })
                .show();
    }

    private void updateTypeButton(MaterialButton btnType, int type) {
        if (type == 1) {
            btnType.setText("类型：主分类关键词");
        } else if (type == 2) {
            btnType.setText("类型：子分类关键词");
        } else {
            btnType.setText("类型：商户名关键词");
        }
    }

    private void updateCategoryButton(MaterialButton btnCategory, SelectionState state) {
        if (state.type == 3) {
            btnCategory.setEnabled(false);
            btnCategory.setText("关联分类：不绑定");
            return;
        }
        btnCategory.setEnabled(true);
        btnCategory.setText("关联分类：" + (state.categoryLabel != null ? state.categoryLabel : "请选择"));
    }

    private static class SelectionState {
        int type = 3;
        Long categoryId = null;
        Long subCategoryId = null;
        String categoryLabel = null;
    }

    private String resolveCategoryLabel(SelectionState state) {
        if (state == null) {
            return null;
        }
        if (state.type == 3) {
            return null;
        }
        if (state.categoryId == null || state.categoryId <= 0) {
            return null;
        }
        Category matched = null;
        for (Category c : cachedCategories) {
            if (c != null && c.getId() == state.categoryId) {
                matched = c;
                break;
            }
        }
        if (matched == null) {
            return null;
        }
        if (state.type == 1) {
            return matched.getName();
        }
        if (state.type == 2) {
            if (state.subCategoryId == null || state.subCategoryId <= 0) {
                return matched.getName();
            }
            List<Category.SubCategory> subs = matched.getSubCategories();
            if (subs != null) {
                for (Category.SubCategory sc : subs) {
                    if (sc != null && sc.getId() == state.subCategoryId) {
                        return matched.getName() + " > " + sc.getName();
                    }
                }
            }
            return matched.getName();
        }
        return null;
    }

    private void showSortDialog() {
        String[] options = new String[]{"更新时间（新到旧）", "更新时间（旧到新）", "关键词（A-Z）", "关键词（Z-A）"};
        new AlertDialog.Builder(this)
                .setTitle("排序")
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        viewModel.setSort("updateTime", "desc");
                    } else if (which == 1) {
                        viewModel.setSort("updateTime", "asc");
                    } else if (which == 2) {
                        viewModel.setSort("keyword", "asc");
                    } else if (which == 3) {
                        viewModel.setSort("keyword", "desc");
                    }
                })
                .show();
    }

    private void showDeleteConfirm(Set<Long> ids) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定删除已选择的关键词吗？")
                .setPositiveButton("删除", (d, w) -> {
                    viewModel.deleteSelected(ids).observe(this, resp -> {
                        if (resp != null && resp.isSuccess()) {
                            showToast("删除成功");
                            adapter.setSelectionMode(false);
                            updateSelectionUi(0);
                        } else {
                            showToast(resp != null && resp.getMessage() != null ? resp.getMessage() : "删除失败");
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void updateSelectionUi(int count) {
        MenuItem item = binding.toolbar.getMenu().findItem(R.id.action_select);
        if (item == null) {
            return;
        }
        if (adapter != null && adapter.isSelectionMode()) {
            item.setTitle(count > 0 ? "删除(" + count + ")" : "取消");
        } else {
            item.setTitle("批量删除");
        }
    }

    @Override
    public void onRequestEdit(CategoryKeyword item) {
        showEditDialog(item);
    }

    @Override
    public void onRequestDelete(CategoryKeyword item) {
        if (item == null || item.getId() == null) return;
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除关键词 \"" + item.getKeyword() + "\" 吗？")
                .setPositiveButton("删除", (d, w) -> {
                    List<Long> ids = new ArrayList<>();
                    ids.add(item.getId());
                    viewModel.deleteKeywords(ids).observe(this, resp -> {
                        if (resp != null && resp.isSuccess()) {
                            showToast("删除成功");
                        } else {
                            showToast(resp != null && resp.getMessage() != null ? resp.getMessage() : "删除失败");
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public void onSelectionChanged(int count) {
        updateSelectionUi(count);
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
