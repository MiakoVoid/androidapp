package com.example.greenfinance.presentation.avatar.viewmodel;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.repository.repositoryImpl.AvatarMemoryCache;
import com.example.greenfinance.data.repository.repositoryImpl.AvatarRepository;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.presentation.common.BaseViewModel;

public class AvatarViewModel extends BaseViewModel {
    private final AvatarRepository repository;

    private final MutableLiveData<String> avatarLocalPath = new MutableLiveData<>(null);
    private final MutableLiveData<String> avatarRemoteUrl = new MutableLiveData<>(null);

    public AvatarViewModel(@NonNull Application application) {
        this(application, new AvatarRepository());
    }

    public AvatarViewModel(@NonNull Application application, AvatarRepository repository) {
        super(application);
        this.repository = repository;
        refreshFromCache();
    }

    public LiveData<String> getAvatarLocalPath() {
        return avatarLocalPath;
    }

    public LiveData<String> getAvatarRemoteUrl() {
        return avatarRemoteUrl;
    }

    public void refreshFromCache() {
        AvatarMemoryCache.AvatarState s = AvatarMemoryCache.get();
        if (s != null && (s.localAbsolutePath != null || s.remoteUrl != null)) {
            avatarLocalPath.setValue(s.localAbsolutePath);
            avatarRemoteUrl.setValue(s.remoteUrl);
            return;
        }
        avatarLocalPath.setValue(SecurePreferences.getAvatarLocalPath());
        String url = SecurePreferences.getAvatarUri();
        if (url == null || url.trim().isEmpty()) {
            String remotePath = SecurePreferences.getAvatarRemotePath();
            url = AvatarRepository.buildAvatarUrl(remotePath);
        }
        avatarRemoteUrl.setValue(url);
    }

    @Override
    public void refresh() {
        // no-op: 头像仅在更新成功后刷新
    }

    public LiveData<BaseResponse<AvatarRepository.AvatarUpdateResult>> updateAvatar(Uri sourceUri) {
        long userId = SecurePreferences.getUserId();
        _loading.setValue(true);
        _error.setValue(null);

        LiveData<BaseResponse<AvatarRepository.AvatarUpdateResult>> call = repository.updateAvatar(getApplication(), userId, sourceUri);
        observeOnce(call, resp -> {
            _loading.setValue(false);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                AvatarRepository.AvatarUpdateResult data = resp.getData();
                avatarLocalPath.setValue(data.localAbsolutePath);
                avatarRemoteUrl.setValue(data.remoteUrl);
                return;
            }
            String msg = resp != null ? resp.getMessage() : "头像更新失败";
            if (msg == null || msg.trim().isEmpty()) {
                msg = "头像更新失败";
            }
            _error.setValue(msg);
        });
        return call;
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
            if (modelClass.isAssignableFrom(AvatarViewModel.class)) {
                return (T) new AvatarViewModel(application);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
