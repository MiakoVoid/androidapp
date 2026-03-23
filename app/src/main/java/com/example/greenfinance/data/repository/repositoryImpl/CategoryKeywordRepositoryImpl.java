package com.example.greenfinance.data.repository.repositoryImpl;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.CategoryKeyword;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.CategoryKeywordService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.remote.response.KeywordListResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryKeywordRepositoryImpl {
    private final CategoryKeywordService service;

    public CategoryKeywordRepositoryImpl() {
        this(ApiClient.getCategoryKeywordService());
    }

    public CategoryKeywordRepositoryImpl(CategoryKeywordService service) {
        this.service = service;
    }

    public LiveData<BaseResponse<KeywordListResponse>> list(int page, int size, String keyword, String matchValue, Integer type, Long categoryId, Long subCategoryId) {
        MutableLiveData<BaseResponse<KeywordListResponse>> liveData = new MutableLiveData<>();
        Long userId = SecurePreferences.getUserId();
        service.list(page, size, keyword, userId > 0 ? userId : null, matchValue, type, categoryId, subCategoryId).enqueue(new Callback<BaseResponse<KeywordListResponse>>() {
            @Override
            public void onResponse(Call<BaseResponse<KeywordListResponse>> call, Response<BaseResponse<KeywordListResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    BaseResponse<KeywordListResponse> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("加载失败");
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<KeywordListResponse>> call, Throwable t) {
                BaseResponse<KeywordListResponse> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("网络超时，请重试");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<CategoryKeyword>> create(CategoryKeyword body) {
        MutableLiveData<BaseResponse<CategoryKeyword>> liveData = new MutableLiveData<>();
        Long userId = SecurePreferences.getUserId();
        if (userId != null && userId > 0) {
            body.setUserId(userId);
        }
        service.create(body).enqueue(new Callback<BaseResponse<CategoryKeyword>>() {
            @Override
            public void onResponse(Call<BaseResponse<CategoryKeyword>> call, Response<BaseResponse<CategoryKeyword>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    BaseResponse<CategoryKeyword> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("新增失败");
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<CategoryKeyword>> call, Throwable t) {
                BaseResponse<CategoryKeyword> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("网络超时，请重试");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<CategoryKeyword>> update(long id, CategoryKeyword body) {
        MutableLiveData<BaseResponse<CategoryKeyword>> liveData = new MutableLiveData<>();
        body.setId(id);
        Long userId = SecurePreferences.getUserId();
        if (userId != null && userId > 0) {
            body.setUserId(userId);
        }
        service.update(body).enqueue(new Callback<BaseResponse<CategoryKeyword>>() {
            @Override
            public void onResponse(Call<BaseResponse<CategoryKeyword>> call, Response<BaseResponse<CategoryKeyword>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    BaseResponse<CategoryKeyword> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("更新失败");
                    liveData.setValue(error);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<CategoryKeyword>> call, Throwable t) {
                BaseResponse<CategoryKeyword> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("网络超时，请重试");
                liveData.setValue(error);
            }
        });
        return liveData;
    }

    public LiveData<BaseResponse<Void>> batchDelete(List<Long> ids) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        if (ids == null || ids.isEmpty()) {
            BaseResponse<Void> ok = new BaseResponse<>();
            ok.setSuccess(true);
            ok.setMessage("success");
            liveData.setValue(ok);
            return liveData;
        }
        deleteSequential(ids, 0, liveData);
        return liveData;
    }

    private void deleteSequential(List<Long> ids, int index, MutableLiveData<BaseResponse<Void>> liveData) {
        if (index >= ids.size()) {
            BaseResponse<Void> ok = new BaseResponse<>();
            ok.setSuccess(true);
            ok.setMessage("success");
            liveData.setValue(ok);
            return;
        }
        Long id = ids.get(index);
        if (id == null || id <= 0) {
            deleteSequential(ids, index + 1, liveData);
            return;
        }
        service.delete(id).enqueue(new Callback<BaseResponse<Void>>() {
            @Override
            public void onResponse(Call<BaseResponse<Void>> call, Response<BaseResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    deleteSequential(ids, index + 1, liveData);
                    return;
                }
                BaseResponse<Void> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("删除失败");
                liveData.setValue(error);
            }

            @Override
            public void onFailure(Call<BaseResponse<Void>> call, Throwable t) {
                BaseResponse<Void> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("网络超时，请重试");
                liveData.setValue(error);
            }
        });
    }
}
