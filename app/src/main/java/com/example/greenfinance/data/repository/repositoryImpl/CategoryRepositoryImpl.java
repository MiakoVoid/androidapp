package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.event.DataRefreshBus;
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
    private static final long CACHE_VALIDITY = 24 * 60 * 60 * 1000L; // 24 hours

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
        
        // 尝试从缓存加载
        if (loadFromCache(type, liveData)) {
            return liveData;
        }
        
        categoryService.getCategories(type).enqueue(new Callback<BaseResponse<List<Category>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<Category>>> call, Response<BaseResponse<List<Category>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                    // 保存到缓存
                    saveToCache(type, response.body());
                } else {
                    Log.e(TAG, "获取分类列表失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<List<Category>>> call, Throwable t) {
                Log.e(TAG, "获取分类列表网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        
        return liveData;
    }

    @Override
    public LiveData<BaseResponse<List<String>>> getIconLibrary() {
        MutableLiveData<BaseResponse<List<String>>> liveData = new MutableLiveData<>();
        categoryService.getIconLibrary().enqueue(new Callback<BaseResponse<List<String>>>() {
            @Override
            public void onResponse(Call<BaseResponse<List<String>>> call, Response<BaseResponse<List<String>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    Log.e(TAG, "获取图标库失败: " + response.message());
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<List<String>>> call, Throwable t) {
                Log.e(TAG, "获取图标库网络错误: " + t.getMessage(), t);
                liveData.setValue(null);
            }
        });
        return liveData;
    }
    
    private boolean loadFromCache(int type, MutableLiveData<BaseResponse<List<Category>>> liveData) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String dataKey = type == 1 ? KEY_CATEGORIES_EXPENSE : KEY_CATEGORIES_INCOME;
        String timeKey = type == 1 ? KEY_CACHE_TIME_EXPENSE : KEY_CACHE_TIME_INCOME;
        long lastTime = prefs.getLong(timeKey, 0);
        
        // 检查缓存是否有效（24小时）
        if (System.currentTimeMillis() - lastTime < CACHE_VALIDITY) {
            String json = prefs.getString(dataKey, null);
            if (json != null) {
                try {
                    if (json.contains("\"iconIdentifier\"")) {
                        prefs.edit().remove(dataKey).remove(timeKey).apply();
                        return false;
                    }
                    Type listType = new TypeToken<List<Category>>(){}.getType();
                    List<Category> list = ApiClient.getGson().fromJson(json, listType);
                    if (!hasAnyCategoryIcon(list)) {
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
        }
        return false;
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
            if (icon != null && !icon.trim().isEmpty()) {
                return true;
            }
            List<Category.SubCategory> subs = category.getSubCategories();
            if (subs != null) {
                for (Category.SubCategory sub : subs) {
                    if (sub == null) {
                        continue;
                    }
                    String subIcon = sub.getCategoryIcon();
                    if (subIcon != null && !subIcon.trim().isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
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
