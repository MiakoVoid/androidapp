package com.example.greenfinance.presentation.keyword.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.common.util.KeywordValidator;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.model.CategoryKeyword;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.KeywordListResponse;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryKeywordRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.CategoryRepositoryImpl;
import com.example.greenfinance.data.repository.CategoryRepository;
import com.example.greenfinance.presentation.common.BaseViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CategoryKeywordViewModel extends BaseViewModel {
    private final CategoryKeywordRepositoryImpl repository;
    private final CategoryRepository categoryRepository;
    private final Map<Long, String> categoryNameMap = new HashMap<>();
    private final Map<Long, String> subCategoryNameMap = new HashMap<>();

    private final MutableLiveData<List<CategoryKeyword>> _items = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<CategoryKeyword>> items = _items;

    private final MutableLiveData<Boolean> _empty = new MutableLiveData<>(false);
    public final LiveData<Boolean> empty = _empty;

    private final MutableLiveData<Boolean> _paging = new MutableLiveData<>(false);
    public final LiveData<Boolean> paging = _paging;

    private final MutableLiveData<Boolean> _hasMore = new MutableLiveData<>(true);
    public final LiveData<Boolean> hasMore = _hasMore;

    private final MutableLiveData<Boolean> _deleting = new MutableLiveData<>(false);
    public final LiveData<Boolean> deleting = _deleting;

    private int page = 1;
    private final int pageSize = 20;
    private String query = null;
    private String sortBy = "updateTime";
    private String order = "desc";

    public CategoryKeywordViewModel(@NonNull Application application) {
        this(application, new CategoryKeywordRepositoryImpl());
    }

    public CategoryKeywordViewModel(@NonNull Application application, CategoryKeywordRepositoryImpl repository) {
        super(application);
        this.repository = repository;
        this.categoryRepository = CategoryRepositoryImpl.getInstance(application);
        preloadCategories();
    }

    @Override
    public void refresh() {
        page = 1;
        _hasMore.setValue(true);
        _loading.setValue(true);
        _error.setValue(null);
        _empty.setValue(false);
        observeOnce(repository.list(page, pageSize, query, null, null, null, null), this::handleListFirstPage);
    }

    public void loadMore() {
        Boolean more = _hasMore.getValue();
        if (more == null || !more) {
            return;
        }
        Boolean isPaging = _paging.getValue();
        if (isPaging != null && isPaging) {
            return;
        }
        _paging.setValue(true);
        observeOnce(repository.list(page + 1, pageSize, query, null, null, null, null), this::handleListMore);
    }

    public void setQuery(String q) {
        if (q != null) {
            q = q.trim();
        }
        if (q != null && q.isEmpty()) {
            q = null;
        }
        query = q;
        refresh();
    }

    public void setSort(String sortBy, String order) {
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            this.sortBy = sortBy.trim();
        }
        if (order != null && !order.trim().isEmpty()) {
            this.order = order.trim();
        }
        refresh();
    }

    public LiveData<BaseResponse<CategoryKeyword>> createKeyword(String rawKeyword) {
        return createKeyword(rawKeyword, null, 3, null, null, 50);
    }

    public LiveData<BaseResponse<CategoryKeyword>> createKeyword(String rawKeyword, String rawMatchValue, Integer type, Long categoryId, Long subCategoryId, Integer weight) {
        MutableLiveData<BaseResponse<CategoryKeyword>> liveData = new MutableLiveData<>();
        String keyword = KeywordValidator.sanitize(rawKeyword);
        String err = KeywordValidator.validate(keyword);
        if (err != null) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage(err);
            liveData.setValue(e);
            return liveData;
        }
        String matchValue = KeywordValidator.sanitize(rawMatchValue);
        String mvErr = validateMatchValue(matchValue);
        if (mvErr != null) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage(mvErr);
            liveData.setValue(e);
            return liveData;
        }
        if (isDuplicate(keyword, matchValue, null)) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage("关键词已存在");
            liveData.setValue(e);
            return liveData;
        }

        CategoryKeyword body = new CategoryKeyword();
        body.setKeyword(keyword);
        body.setMatchValue(matchValue);
        body.setType(type != null ? type : 3);
        body.setCategoryId(categoryId);
        body.setSubCategoryId(subCategoryId);
        body.setStatus(1);
        body.setWeight(weight != null ? weight : 50);

        observeOnce(repository.create(body), resp -> {
            liveData.setValue(resp);
            if (resp != null && resp.isSuccess()) {
                refresh();
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<CategoryKeyword>> updateKeyword(long id, String rawKeyword) {
        CategoryKeyword src = findById(id);
        return updateKeywordFull(
                id,
                rawKeyword,
                src != null ? src.getMatchValue() : null,
                src != null ? src.getType() : 3,
                src != null ? src.getCategoryId() : null,
                src != null ? src.getSubCategoryId() : null,
                src != null ? src.getWeight() : null,
                src != null ? src.getStatus() : null
        );
    }

    public LiveData<BaseResponse<CategoryKeyword>> updateKeywordFull(
            long id,
            String rawKeyword,
            String rawMatchValue,
            Integer type,
            Long categoryId,
            Long subCategoryId,
            Integer weight,
            Integer status
    ) {
        MutableLiveData<BaseResponse<CategoryKeyword>> liveData = new MutableLiveData<>();
        String keyword = KeywordValidator.sanitize(rawKeyword);
        String err = KeywordValidator.validate(keyword);
        if (err != null) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage(err);
            liveData.setValue(e);
            return liveData;
        }
        String matchValue = KeywordValidator.sanitize(rawMatchValue);
        String mvErr = validateMatchValue(matchValue);
        if (mvErr != null) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage(mvErr);
            liveData.setValue(e);
            return liveData;
        }
        String bindErr = validateBinding(type, categoryId, subCategoryId);
        if (bindErr != null) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage(bindErr);
            liveData.setValue(e);
            return liveData;
        }
        if (isDuplicate(keyword, matchValue, id)) {
            BaseResponse<CategoryKeyword> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage("关键词已存在");
            liveData.setValue(e);
            return liveData;
        }

        CategoryKeyword body = new CategoryKeyword();
        body.setKeyword(keyword);
        body.setMatchValue(matchValue);
        body.setType(type != null ? type : 3);
        body.setCategoryId(categoryId);
        body.setSubCategoryId(subCategoryId);
        body.setWeight(weight != null ? weight : 50);
        body.setStatus(status != null ? status : 1);

        observeOnce(repository.update(id, body), resp -> {
            liveData.setValue(resp);
            if (resp != null && resp.isSuccess()) {
                updateItemInPlaceFull(id, body);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Void>> deleteKeywords(List<Long> ids) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        if (ids == null || ids.isEmpty()) {
            BaseResponse<Void> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage("请选择要删除的关键词");
            liveData.setValue(e);
            return liveData;
        }
        _deleting.setValue(true);
        observeOnce(repository.batchDelete(ids), resp -> {
            _deleting.setValue(false);
            liveData.setValue(resp);
            if (resp != null && resp.isSuccess()) {
                // 本地数据同步更新：立即从列表中移除
                List<CategoryKeyword> cur = _items.getValue();
                if (cur != null) {
                    List<CategoryKeyword> updated = new ArrayList<>(cur);
                    for (Long id : ids) {
                        for (int i = 0; i < updated.size(); i++) {
                            if (id.equals(updated.get(i).getId())) {
                                updated.remove(i);
                                break;
                            }
                        }
                    }
                    _items.setValue(updated);
                    _empty.setValue(updated.isEmpty());
                }
                // 也可以按需刷新，但立即移除保证了更好的响应速度
                // refresh(); 
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Void>> deleteSelected(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
            BaseResponse<Void> e = new BaseResponse<>();
            e.setSuccess(false);
            e.setMessage("请选择要删除的关键词");
            liveData.setValue(e);
            return liveData;
        }
        return deleteKeywords(new ArrayList<>(ids));
    }

    private void handleListFirstPage(BaseResponse<KeywordListResponse> response) {
        _loading.setValue(false);
        if (response != null && response.isSuccess() && response.getData() != null) {
            List<CategoryKeyword> records = response.getData().getRecords();
            if (records == null) {
                records = new ArrayList<>();
            }
            enrich(records);
            sortRecords(records);
            _items.setValue(records);
            _empty.setValue(records.isEmpty());
            page = 1;
            _hasMore.setValue(records.size() >= pageSize);
            return;
        }
        _items.setValue(new ArrayList<>());
        _empty.setValue(true);
        _hasMore.setValue(false);
        _error.setValue(response != null && response.getMessage() != null ? response.getMessage() : "加载失败");
    }

    private void handleListMore(BaseResponse<KeywordListResponse> response) {
        _paging.setValue(false);
        if (response != null && response.isSuccess() && response.getData() != null) {
            List<CategoryKeyword> records = response.getData().getRecords();
            if (records == null) {
                records = new ArrayList<>();
            }
            enrich(records);
            sortRecords(records);
            List<CategoryKeyword> cur = _items.getValue();
            if (cur == null) {
                cur = new ArrayList<>();
            } else {
                cur = new ArrayList<>(cur);
            }
            cur.addAll(records);
            enrich(cur);
            sortRecords(cur);
            _items.setValue(cur);
            page += 1;
            _hasMore.setValue(records.size() >= pageSize);
            return;
        }
        _hasMore.setValue(false);
        _error.setValue(response != null && response.getMessage() != null ? response.getMessage() : "加载失败");
    }

    private boolean isDuplicate(String keyword, String matchValue, Long selfId) {
        List<CategoryKeyword> list = _items.getValue();
        if (list == null || list.isEmpty()) {
            return false;
        }
        String k = keyword != null ? keyword.trim().toLowerCase() : "";
        String mv = matchValue != null ? matchValue.trim().toLowerCase() : "";
        if (k.isEmpty()) {
            return false;
        }
        for (CategoryKeyword it : list) {
            if (it == null || it.getKeyword() == null) {
                continue;
            }
            if (selfId != null && it.getId() != null && it.getId().equals(selfId)) {
                continue;
            }
            String itK = it.getKeyword().trim().toLowerCase();
            String itMv = it.getMatchValue() != null ? it.getMatchValue().trim().toLowerCase() : "";
            if (itK.equals(k) && itMv.equals(mv)) {
                return true;
            }
        }
        return false;
    }

    private String validateMatchValue(String matchValue) {
        if (matchValue == null) {
            return "请输入match-value";
        }
        String v = matchValue.trim();
        if (v.isEmpty()) {
            return "请输入match-value";
        }
        if (v.length() > KeywordValidator.MAX_LENGTH) {
            return "match-value长度不能超过" + KeywordValidator.MAX_LENGTH + "个字符";
        }
        return null;
    }

    private String validateBinding(Integer type, Long categoryId, Long subCategoryId) {
        int t = type != null ? type : 3;
        if (t == 1) {
            if (categoryId == null || categoryId <= 0) {
                return "请选择主分类";
            }
            return null;
        }
        if (t == 2) {
            if (categoryId == null || categoryId <= 0) {
                return "请选择主分类";
            }
            if (subCategoryId == null || subCategoryId <= 0) {
                return "请选择子分类";
            }
            return null;
        }
        return null;
    }

    private CategoryKeyword findById(long id) {
        List<CategoryKeyword> list = _items.getValue();
        if (list == null) {
            return null;
        }
        for (CategoryKeyword it : list) {
            if (it != null && it.getId() != null && it.getId() == id) {
                return it;
            }
        }
        return null;
    }

    private void updateItemInPlace(long id, String keyword) {
        List<CategoryKeyword> list = _items.getValue();
        if (list == null || list.isEmpty()) {
            refresh();
            return;
        }
        List<CategoryKeyword> next = new ArrayList<>(list);
        boolean updated = false;
        for (int i = 0; i < next.size(); i++) {
            CategoryKeyword it = next.get(i);
            if (it != null && it.getId() != null && it.getId() == id) {
                it.setKeyword(keyword);
                updated = true;
                break;
            }
        }
        if (updated) {
            enrich(next);
            sortRecords(next);
            _items.setValue(next);
        } else {
            refresh();
        }
    }

    private void updateItemInPlaceFull(long id, CategoryKeyword patch) {
        if (patch == null) {
            refresh();
            return;
        }
        List<CategoryKeyword> list = _items.getValue();
        if (list == null || list.isEmpty()) {
            refresh();
            return;
        }
        List<CategoryKeyword> next = new ArrayList<>(list);
        boolean updated = false;
        for (int i = 0; i < next.size(); i++) {
            CategoryKeyword it = next.get(i);
            if (it != null && it.getId() != null && it.getId() == id) {
                it.setKeyword(patch.getKeyword());
                it.setMatchValue(patch.getMatchValue());
                it.setType(patch.getType());
                it.setCategoryId(patch.getCategoryId());
                it.setSubCategoryId(patch.getSubCategoryId());
                it.setWeight(patch.getWeight());
                it.setStatus(patch.getStatus());
                updated = true;
                break;
            }
        }
        if (updated) {
            enrich(next);
            sortRecords(next);
            _items.setValue(next);
        } else {
            refresh();
        }
    }

    private void preloadCategories() {
        observeOnce(categoryRepository.getCategories(1), resp -> {
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                putCategories(resp.getData());
                List<CategoryKeyword> list = _items.getValue();
                if (list != null) {
                    List<CategoryKeyword> next = new ArrayList<>(list);
                    enrich(next);
                    _items.setValue(next);
                }
            }
        });
        observeOnce(categoryRepository.getCategories(2), resp -> {
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                putCategories(resp.getData());
                List<CategoryKeyword> list = _items.getValue();
                if (list != null) {
                    List<CategoryKeyword> next = new ArrayList<>(list);
                    enrich(next);
                    _items.setValue(next);
                }
            }
        });
    }

    private void putCategories(List<Category> categories) {
        if (categories == null) {
            return;
        }
        for (Category c : categories) {
            if (c == null) {
                continue;
            }
            categoryNameMap.put(c.getId(), c.getName());
            List<Category.SubCategory> subs = c.getSubCategories();
            if (subs != null) {
                for (Category.SubCategory sc : subs) {
                    if (sc != null) {
                        subCategoryNameMap.put(sc.getId(), sc.getName());
                    }
                }
            }
        }
    }

    private void enrich(List<CategoryKeyword> list) {
        if (list == null) {
            return;
        }
        for (CategoryKeyword kw : list) {
            if (kw == null) {
                continue;
            }
            kw.setCategoryDisplay(buildCategoryDisplay(kw));
            kw.setTypeDisplay(buildTypeDisplay(kw.getType()));
        }
    }

    private String buildTypeDisplay(Integer type) {
        if (type == null) {
            return "";
        }
        if (type == 1) {
            return "主分类";
        }
        if (type == 2) {
            return "子分类";
        }
        if (type == 3) {
            return "商户";
        }
        return String.valueOf(type);
    }

    private String buildCategoryDisplay(CategoryKeyword kw) {
        Integer t = kw.getType();
        Long cid = kw.getCategoryId();
        Long scid = kw.getSubCategoryId();
        String cName = cid != null ? categoryNameMap.get(cid) : null;
        String sName = scid != null ? subCategoryNameMap.get(scid) : null;

        if (t != null && t == 2) {
            String left = cName != null ? cName : (cid != null ? String.valueOf(cid) : "-");
            String right = sName != null ? sName : (scid != null ? String.valueOf(scid) : "-");
            return left + " > " + right;
        }
        if (t != null && t == 1) {
            return cName != null ? cName : (cid != null ? String.valueOf(cid) : "-");
        }
        if (t != null && t == 3) {
            if (cName != null) {
                return cName;
            }
            String mv = kw.getMatchValue();
            if (mv != null) {
                mv = mv.trim();
            }
            return mv != null && !mv.isEmpty() ? mv : "-";
        }
        if (cName != null && sName != null) {
            return cName + " > " + sName;
        }
        if (cName != null) {
            return cName;
        }
        return "-";
    }

    private void sortRecords(List<CategoryKeyword> list) {
        if (list == null || list.size() <= 1) {
            return;
        }
        boolean asc = "asc".equalsIgnoreCase(order);
        if ("keyword".equalsIgnoreCase(sortBy)) {
            list.sort((a, b) -> {
                String ak = a != null && a.getKeyword() != null ? a.getKeyword() : "";
                String bk = b != null && b.getKeyword() != null ? b.getKeyword() : "";
                int cmp = ak.compareToIgnoreCase(bk);
                return asc ? cmp : -cmp;
            });
            return;
        }
        list.sort((a, b) -> {
            String at = a != null && a.getUpdateTime() != null ? a.getUpdateTime() : "";
            String bt = b != null && b.getUpdateTime() != null ? b.getUpdateTime() : "";
            int cmp = at.compareTo(bt);
            return asc ? cmp : -cmp;
        });
    }

    public static class Factory implements androidx.lifecycle.ViewModelProvider.Factory {
        private final Application application;

        public Factory(Application application) {
            this.application = application;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(CategoryKeywordViewModel.class)) {
                return (T) new CategoryKeywordViewModel(application);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
