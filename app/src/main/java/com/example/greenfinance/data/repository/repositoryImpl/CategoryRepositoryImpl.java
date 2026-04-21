package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.event.DataRefreshBus;
import com.example.greenfinance.common.util.IconUtils;
import com.example.greenfinance.data.model.Category;
import com.example.greenfinance.data.model.SubCategoryRequest;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.CategoryService;
import com.example.greenfinance.data.remote.api.SubCategoryService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.CategoryRepository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryRepositoryImpl implements CategoryRepository {
    private static final String TAG = "CategoryRepositoryImpl";
    private static CategoryRepositoryImpl instance;
    private CategoryService categoryService;
    private SubCategoryService subCategoryService;
    private Context context;
    
    private static final String PREF_NAME = "category_cache";
    private static final String KEY_CATEGORIES_EXPENSE = "categories_expense";
    private static final String KEY_CATEGORIES_INCOME = "categories_income";
    private static final String KEY_CACHE_TIME_EXPENSE = "cache_time_expense";
    private static final String KEY_CACHE_TIME_INCOME = "cache_time_income";
    private static final long CACHE_VALIDITY = 7 * 24 * 60 * 60 * 1000L; // 7 days

    private CategoryRepositoryImpl(Context context) {
        this.context = context.getApplicationContext();
        categoryService = ApiClient.getCategoryService();
        subCategoryService = ApiClient.getSubCategoryService();
    }
    
    @Override
    public LiveData<BaseResponse<Category>> addCategory(Category category) {
        MutableLiveData<BaseResponse<Category>> liveData = new MutableLiveData<>();
        categoryService.addCategory(category).enqueue(new Callback<BaseResponse<Category>>() {
            @Override
            public void onResponse(Call<BaseResponse<Category>> call, Response<BaseResponse<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Category> body = response.body();
                    liveData.setValue(body);
                    // Invalidate cache
                    clearCache();
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Category>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Category>> updateCategory(Category category) {
        MutableLiveData<BaseResponse<Category>> liveData = new MutableLiveData<>();
        categoryService.updateCategory(category).enqueue(new Callback<BaseResponse<Category>>() {
            @Override
            public void onResponse(Call<BaseResponse<Category>> call, Response<BaseResponse<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Category> body = response.body();
                    liveData.setValue(body);
                    clearCache();
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Category>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Void>> deleteCategory(Long id) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        categoryService.deleteCategory(id).enqueue(new Callback<BaseResponse<Void>>() {
            @Override
            public void onResponse(Call<BaseResponse<Void>> call, Response<BaseResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Void> body = response.body();
                    liveData.setValue(body);
                    clearCache();
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Void>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Object>> addSubCategory(Category.SubCategory subCategory) {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();
        SubCategoryRequest request = buildSubCategoryRequest(subCategory);
        subCategoryService.createSubCategory(request).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> body = response.body();
                    liveData.setValue(body);
                    clearCache();
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Object>> updateSubCategory(Category.SubCategory subCategory) {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();
        SubCategoryRequest request = buildSubCategoryRequest(subCategory);
        subCategoryService.updateSubCategory(request).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> body = response.body();
                    liveData.setValue(body);
                    clearCache();
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<Object>> deleteSubCategory(Long id) {
        MutableLiveData<BaseResponse<Object>> liveData = new MutableLiveData<>();
        subCategoryService.deleteSubCategory(id).enqueue(new Callback<BaseResponse<Object>>() {
            @Override
            public void onResponse(Call<BaseResponse<Object>> call, Response<BaseResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<Object> body = response.body();
                    liveData.setValue(body);
                    clearCache();
                    if (body.isSuccess()) {
                        DataRefreshBus.notifyChanged();
                    }
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<Object>> call, Throwable t) {
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    private SubCategoryRequest buildSubCategoryRequest(Category.SubCategory subCategory) {
        SubCategoryRequest request = new SubCategoryRequest();
        if (subCategory != null) {
            request.setId(subCategory.getId() > 0 ? subCategory.getId() : null);
            request.setCategoryId(subCategory.getCategoryId() > 0 ? subCategory.getCategoryId() : null);
            request.setName(subCategory.getName());
            request.setIconIdentifier(subCategory.getCategoryIcon());
            request.setSortOrder(subCategory.getSortOrder());
        }
        return request;
    }

    private void clearCache() {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    public static synchronized CategoryRepositoryImpl getInstance(Context context) {
        if (instance == null) {
            instance = new CategoryRepositoryImpl(context);
        }
        return instance;
    }

    @Override
    public LiveData<BaseResponse<List<Category>>> getCategories(int type) {
        MutableLiveData<BaseResponse<List<Category>>> liveData = new MutableLiveData<>();
        
        // 1. 尝试从缓存加载（即使过期也返回，以便快速响应）
        loadFromCache(type, liveData);
        
        // 2. 检查缓存是否真的过期，或者没有缓存，这时才发起网络请求更新
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String timeKey = type == 1 ? KEY_CACHE_TIME_EXPENSE : KEY_CACHE_TIME_INCOME;
        long lastTime = prefs.getLong(timeKey, 0);
        
        if (System.currentTimeMillis() - lastTime >= CACHE_VALIDITY || liveData.getValue() == null) {
            categoryService.getCategories(type).enqueue(new Callback<BaseResponse<List<Category>>>() {
                @Override
                public void onResponse(Call<BaseResponse<List<Category>>> call, Response<BaseResponse<List<Category>>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        BaseResponse<List<Category>> body = response.body();
                        if (body.isSuccess() && body.getData() != null) {
                            List<Category> deduplicatedList = deduplicateCategories(body.getData());
                            body.setData(deduplicatedList);
                            
                            liveData.setValue(body);
                            saveToCache(type, body);
                        } else if (liveData.getValue() == null) {
                            // 只有在没缓存的情况下才传递失败的 response
                            liveData.setValue(body);
                        }
                    } else if (liveData.getValue() == null) {
                        Log.e(TAG, "获取分类列表失败: " + response.message());
                        liveData.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse<List<Category>>> call, Throwable t) {
                    if (liveData.getValue() == null) {
                        Log.e(TAG, "获取分类列表网络错误: " + t.getMessage(), t);
                        liveData.setValue(null);
                    }
                }
            });
        }
        
        return liveData;
    }

    private static final String KEY_ICON_LIBRARY = "icon_library";
    private static final String KEY_CACHE_TIME_ICON_LIBRARY = "cache_time_icon_library";

    @Override
    public LiveData<BaseResponse<List<String>>> getIconLibrary() {
        MutableLiveData<BaseResponse<List<String>>> liveData = new MutableLiveData<>();
        
        // 1. 尝试从缓存加载图标库
        loadIconLibraryFromCache(liveData);

        // 2. 检查缓存是否过期
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        long lastTime = prefs.getLong(KEY_CACHE_TIME_ICON_LIBRARY, 0);

        if (System.currentTimeMillis() - lastTime >= CACHE_VALIDITY || liveData.getValue() == null) {
            categoryService.getIconLibrary().enqueue(new Callback<BaseResponse<List<String>>>() {
                @Override
                public void onResponse(Call<BaseResponse<List<String>>> call, Response<BaseResponse<List<String>>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        BaseResponse<List<String>> body = response.body();
                        if (body.isSuccess() && body.getData() != null) {
                            liveData.setValue(body);
                            saveIconLibraryToCache(body);
                        } else if (liveData.getValue() == null) {
                            liveData.setValue(body);
                        }
                    } else if (liveData.getValue() == null) {
                        Log.e(TAG, "获取图标库失败: " + response.message());
                        liveData.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse<List<String>>> call, Throwable t) {
                    if (liveData.getValue() == null) {
                        Log.e(TAG, "获取图标库网络错误: " + t.getMessage(), t);
                        liveData.setValue(null);
                    }
                }
            });
        }
        return liveData;
    }
    
    private boolean loadIconLibraryFromCache(MutableLiveData<BaseResponse<List<String>>> liveData) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        
        String json = prefs.getString(KEY_ICON_LIBRARY, null);
        if (json != null) {
            try {
                Type listType = new TypeToken<List<String>>(){}.getType();
                List<String> list = ApiClient.getGson().fromJson(json, listType);
                
                if (!hasAnyValidIcon(list)) {
                    Log.d(TAG, "图标库缓存中没有有效图标，删除缓存");
                    prefs.edit().remove(KEY_ICON_LIBRARY).remove(KEY_CACHE_TIME_ICON_LIBRARY).apply();
                    return false;
                }
                
                BaseResponse<List<String>> response = new BaseResponse<>();
                response.setCode(200);
                response.setSuccess(true);
                response.setData(list);
                liveData.setValue(response);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "解析图标库缓存失败", e);
            }
        }
        return false;
    }

    private void saveIconLibraryToCache(BaseResponse<List<String>> response) {
        if (response == null || !response.isSuccess() || response.getData() == null) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            String json = ApiClient.getGson().toJson(response.getData());
            editor.putString(KEY_ICON_LIBRARY, json);
            editor.putLong(KEY_CACHE_TIME_ICON_LIBRARY, System.currentTimeMillis());
            editor.apply();
        } catch (Exception e) {
            Log.e(TAG, "保存图标库缓存失败", e);
        }
    }

    private boolean hasAnyValidIcon(List<String> icons) {
        if (icons == null || icons.isEmpty()) return false;
        for (String icon : icons) {
            if (IconUtils.getDrawableResourceId(context, icon) != 0) {
                return true;
            }
        }
        return false;
    }

    private boolean loadFromCache(int type, MutableLiveData<BaseResponse<List<Category>>> liveData) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String dataKey = type == 1 ? KEY_CATEGORIES_EXPENSE : KEY_CATEGORIES_INCOME;
        String timeKey = type == 1 ? KEY_CACHE_TIME_EXPENSE : KEY_CACHE_TIME_INCOME;
        
        String json = prefs.getString(dataKey, null);
        if (json != null) {
            try {
                Type listType = new TypeToken<List<Category>>(){}.getType();
                List<Category> list = ApiClient.getGson().fromJson(json, listType);
                
                // 去重处理（确保旧缓存也被去重）
                list = deduplicateCategories(list);
                
                if (!hasAnyCategoryIcon(list) || isAllOtherCategories(list)) {
                    Log.d(TAG, "分类缓存中没有有效图标或全为‘其他’，删除缓存");
                    prefs.edit().remove(dataKey).remove(timeKey).apply();
                    return false;
                }
                
                BaseResponse<List<Category>> response = new BaseResponse<>();
                response.setCode(200);
                response.setSuccess(true);
                response.setData(list);
                
                liveData.setValue(response);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "解析缓存失败", e);
            }
        }
        return false;
    }

    /**
     * 对分类列表进行去重处理。
     * 如果名称和类型相同，保留子分类更多的那个。
     */
    private List<Category> deduplicateCategories(List<Category> list) {
        if (list == null || list.isEmpty()) return list;
        
        java.util.Map<String, Category> map = new java.util.LinkedHashMap<>();
        for (Category category : list) {
            if (category == null || category.getName() == null) continue;
            
            // 使用名称和类型作为唯一键
            String key = category.getName() + "_" + category.getType();
            if (!map.containsKey(key)) {
                map.put(key, category);
            } else {
                Category existing = map.get(key);
                // 优先保留包含子分类的项，或者 ID 较小的项（通常是预置数据）
                int existingSubSize = existing.getSubCategories() != null ? existing.getSubCategories().size() : 0;
                int currentSubSize = category.getSubCategories() != null ? category.getSubCategories().size() : 0;
                
                if (currentSubSize > existingSubSize) {
                    map.put(key, category);
                }
            }
        }
        return new java.util.ArrayList<>(map.values());
    }

    private boolean hasAnyCategoryIcon(List<Category> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        for (Category category : list) {
            if (category == null) {
                continue;
            }
            String icon = category.getCategoryIcon();
            if (icon != null && IconUtils.getDrawableResourceId(context, icon) != 0) {
                return true;
            }
            List<Category.SubCategory> subs = category.getSubCategories();
            if (subs != null) {
                for (Category.SubCategory sub : subs) {
                    if (sub == null) {
                        continue;
                    }
                    String subIcon = sub.getCategoryIcon();
                    if (subIcon != null && IconUtils.getDrawableResourceId(context, subIcon) != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 判断分类列表是否全部为“其他”分类
     * 如果列表为空，或者所有分类的名称都是“其他”或“其它”，则认为全为其他。
     */
    private boolean isAllOtherCategories(List<Category> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        for (Category category : list) {
            if (category == null) continue;
            String name = category.getName();
            if (name != null && !name.equals("其他") && !name.equals("其它")) {
                return false;
            }
        }
        return true;
    }
    
    private void saveToCache(int type, BaseResponse<List<Category>> response) {
        if (response == null || !response.isSuccess() || response.getData() == null) return;
        
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            
            String json = ApiClient.getGson().toJson(response.getData());
            editor.putString(type == 1 ? KEY_CATEGORIES_EXPENSE : KEY_CATEGORIES_INCOME, json);
            editor.putLong(type == 1 ? KEY_CACHE_TIME_EXPENSE : KEY_CACHE_TIME_INCOME, System.currentTimeMillis());
            
            editor.apply();
        } catch (Exception e) {
            Log.e(TAG, "保存缓存失败", e);
        }
    }
}
