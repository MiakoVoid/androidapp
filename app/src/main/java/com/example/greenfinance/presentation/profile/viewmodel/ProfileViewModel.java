package com.example.greenfinance.presentation.profile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.repositoryImpl.ProfileRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.SystemConfigRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.UserRepositoryImpl;
import com.example.greenfinance.data.repository.repositoryImpl.AvatarRepository;
import com.example.greenfinance.data.repository.repositoryImpl.AuthRepositoryImpl;
import com.example.greenfinance.data.repository.AuthRepository;
import com.example.greenfinance.data.repository.ProfileRepository;
import com.example.greenfinance.data.model.AuthResult;

public class ProfileViewModel extends AndroidViewModel {

    private final ProfileRepository repository;
    private final SystemConfigRepositoryImpl systemConfigRepository;
    private final UserRepositoryImpl userRepository;
    private final AvatarRepository avatarRepository;
    private final AuthRepository authRepository;
    private final boolean enableRemoteSync;
    private final boolean useSecurePreferences;

    private final MutableLiveData<Boolean> aiEnabled = new MutableLiveData<>();
    private final MutableLiveData<Boolean> autoCreateCategory = new MutableLiveData<>();
    private final MutableLiveData<Boolean> checkBeforeBilling = new MutableLiveData<>();
    private final MutableLiveData<Integer> firstDayOfMonth = new MutableLiveData<>();
    private final MutableLiveData<Integer> weekStartDay = new MutableLiveData<>();
    private final MutableLiveData<String> nickname = new MutableLiveData<>();
    private final MutableLiveData<String> userMeta = new MutableLiveData<>();
    private final MutableLiveData<Boolean> hasAiKey = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSyncingFirstDay = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isLoadingProfile = new MutableLiveData<>(false);

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = ProfileRepositoryImpl.getInstance(application);
        systemConfigRepository = SystemConfigRepositoryImpl.getInstance();
        userRepository = UserRepositoryImpl.getInstance();
        avatarRepository = new AvatarRepository();
        authRepository = new AuthRepositoryImpl();
        enableRemoteSync = true;
        useSecurePreferences = true;
        loadData();
        refreshFromServer();
    }

    public ProfileViewModel(@NonNull Application application, ProfileRepository repository) {
        super(application);
        this.repository = repository;
        systemConfigRepository = SystemConfigRepositoryImpl.getInstance();
        userRepository = UserRepositoryImpl.getInstance();
        avatarRepository = new AvatarRepository();
        authRepository = new AuthRepositoryImpl();
        enableRemoteSync = false;
        useSecurePreferences = false;
        loadData();
    }

    private void loadData() {
        aiEnabled.setValue(repository.isAiEnabled());
        autoCreateCategory.setValue(repository.isAutoCreateCategoryEnabled());
        checkBeforeBilling.setValue("1".equals(SecurePreferences.getCheckBeforeBilling()));
        if (useSecurePreferences) {
            firstDayOfMonth.setValue(SecurePreferences.getBillMonthStartDay());
            weekStartDay.setValue(SecurePreferences.getWeekStartDay());
        } else {
            firstDayOfMonth.setValue(repository.getFirstDayOfMonth());
            weekStartDay.setValue(repository.getWeekStartDay());
        }
        nickname.setValue(repository.getNickname());
        hasAiKey.setValue(repository.hasAiKey());
    }

    public LiveData<Boolean> getAiEnabled() {
        return aiEnabled;
    }

    public LiveData<Boolean> getAutoCreateCategory() {
        return autoCreateCategory;
    }

    public LiveData<Boolean> getCheckBeforeBilling() {
        return checkBeforeBilling;
    }

    public LiveData<Integer> getFirstDayOfMonth() {
        return firstDayOfMonth;
    }

    public LiveData<Integer> getWeekStartDay() {
        return weekStartDay;
    }

    public LiveData<String> getNickname() {
        return nickname;
    }

    public LiveData<String> getUserMeta() {
        return userMeta;
    }

    public LiveData<Boolean> getHasAiKey() {
        return hasAiKey;
    }
    
    public LiveData<String> getMessage() {
        return message;
    }
    
    public LiveData<Boolean> getIsSyncingFirstDay() {
        return isSyncingFirstDay;
    }

    public LiveData<Boolean> getIsLoadingProfile() {
        return isLoadingProfile;
    }

    public void setAiEnabled(boolean enabled) {
        repository.setAiEnabled(enabled);
        aiEnabled.setValue(enabled);
        if (enableRemoteSync) {
            observeOnce(systemConfigRepository.setConfigValue("ai_recognition_enabled", enabled ? "1" : "0"), response -> {
                if (response == null || !response.isSuccess()) {
                    message.setValue("AI开关同步失败，请检查网络");
                }
            });
        }
    }

    public void setAutoCreateCategory(boolean enabled) {
        repository.setAutoCreateCategoryEnabled(enabled);
        autoCreateCategory.setValue(enabled);
        if (enableRemoteSync) {
            observeOnce(systemConfigRepository.setConfigValue("autoCreateCategory", enabled ? "1" : "0"), response -> {
                if (response == null || !response.isSuccess()) {
                    message.setValue("自动创建分类同步失败，请检查网络");
                }
            });
        }
    }

    public void setCheckBeforeBilling(boolean enabled) {
        String value = enabled ? "1" : "0";
        SecurePreferences.setCheckBeforeBilling(value);
        checkBeforeBilling.setValue(enabled);
        if (enableRemoteSync) {
            observeOnce(systemConfigRepository.setConfigValue("check", value), response -> {
                if (response == null || !response.isSuccess()) {
                    message.setValue("确认配置同步失败，请检查网络");
                }
            });
        }
    }

    public void setFirstDayOfMonth(int day) {
        repository.setFirstDayOfMonth(day);
        if (useSecurePreferences) {
            SecurePreferences.setBillMonthStartDay(day);
        }
        firstDayOfMonth.setValue(day);
        
        if (enableRemoteSync) {
            isSyncingFirstDay.setValue(true);
            observeOnce(systemConfigRepository.setFirstDayOfMonth(day), response -> {
                isSyncingFirstDay.setValue(false);
                if (response == null || !response.isSuccess()) {
                    message.setValue("账单起始日同步失败，请检查网络");
                }
            });
        }
    }

    public void setWeekStartDay(int day) {
        repository.setWeekStartDay(day);
        if (useSecurePreferences) {
            SecurePreferences.setWeekStartDay(day);
        }
        weekStartDay.setValue(day);
        if (enableRemoteSync) {
            observeOnce(systemConfigRepository.setConfigValue("week_start_day", String.valueOf(day)), response -> {
                if (response == null || !response.isSuccess()) {
                    message.setValue("周起始日同步失败，请检查网络");
                }
            });
        }
    }

    public void saveAiKey(String key) {
        if (key == null || key.isEmpty()) {
            message.setValue("请输入密钥");
            return;
        }
        repository.saveAiKey(key);
        hasAiKey.setValue(true);
        if (enableRemoteSync) {
            observeOnce(systemConfigRepository.setConfigValue("ai_key", key), response -> {
                if (response == null || !response.isSuccess()) {
                    message.setValue("密钥同步失败，请检查网络");
                } else {
                    message.setValue("密钥已保存");
                }
            });
        } else {
            message.setValue("密钥已保存");
        }
    }

    public void refreshFromServer() {
        if (!enableRemoteSync) {
            return;
        }
        isLoadingProfile.setValue(true);
        userRepository.getProfile().observeForever(new androidx.lifecycle.Observer<BaseResponse<User>>() {
            @Override
            public void onChanged(BaseResponse<User> response) {
                userRepository.getProfile().removeObserver(this);
                isLoadingProfile.setValue(false);
                if (response != null && response.isSuccess() && response.getData() != null) {
                    User user = response.getData();
                    if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                        nickname.setValue(user.getUsername());
                        repository.setNickname(user.getUsername());
                    }
                    
                    // 同步头像路径
                    if (user.getAvatarPath() != null && !user.getAvatarPath().isEmpty()) {
                        SecurePreferences.saveAvatarLocalPath(user.getAvatarPath());
                        // 同时尝试构建远程URL（如果路径是相对路径）
                        String remoteUrl = AvatarRepository.buildAvatarUrl(user.getAvatarPath());
                        SecurePreferences.saveAvatarUri(remoteUrl);
                    }

                    String meta = buildUserMeta(user);
                    userMeta.setValue(meta);
                } else {
                    message.setValue("获取个人信息失败，请检查网络");
                }
            }
        });

        systemConfigRepository.getFirstDayOfMonth().observeForever(new androidx.lifecycle.Observer<BaseResponse<Integer>>() {
            @Override
            public void onChanged(BaseResponse<Integer> response) {
                systemConfigRepository.getFirstDayOfMonth().removeObserver(this);
                if (response != null && response.isSuccess() && response.getData() != null) {
                    int day = response.getData();
                    if (day >= 1 && day <= 28) {
                        SecurePreferences.setBillMonthStartDay(day);
                        firstDayOfMonth.setValue(day);
                    }
                }
            }
        });

        systemConfigRepository.getConfigValue("week_start_day").observeForever(new androidx.lifecycle.Observer<BaseResponse<String>>() {
            @Override
            public void onChanged(BaseResponse<String> response) {
                systemConfigRepository.getConfigValue("week_start_day").removeObserver(this);
                if (response != null && response.isSuccess() && response.getData() != null) {
                    try {
                        String data = response.getData();
                        int day = Integer.parseInt(data.trim());
                        SecurePreferences.setWeekStartDay(day);
                        weekStartDay.setValue(day);
                    } catch (Exception ignored) {
                    }
                }
            }
        });

        systemConfigRepository.getConfigValue("ai_recognition_enabled").observeForever(new androidx.lifecycle.Observer<BaseResponse<String>>() {
            @Override
            public void onChanged(BaseResponse<String> response) {
                systemConfigRepository.getConfigValue("ai_recognition_enabled").removeObserver(this);
                if (response != null && response.isSuccess() && response.getData() != null) {
                    String data = response.getData();
                    boolean enabled = "1".equals(data.trim()) || "true".equalsIgnoreCase(data.trim());
                    repository.setAiEnabled(enabled);
                    aiEnabled.setValue(enabled);
                }
            }
        });

        systemConfigRepository.getConfigValue("autoCreateCategory").observeForever(new androidx.lifecycle.Observer<BaseResponse<String>>() {
            @Override
            public void onChanged(BaseResponse<String> response) {
                systemConfigRepository.getConfigValue("autoCreateCategory").removeObserver(this);
                if (response != null && response.isSuccess() && response.getData() != null) {
                    String data = response.getData();
                    boolean enabled = "1".equals(data.trim()) || "true".equalsIgnoreCase(data.trim());
                    repository.setAutoCreateCategoryEnabled(enabled);
                    autoCreateCategory.setValue(enabled);
                }
            }
        });
    }

    private <T> void observeOnce(LiveData<BaseResponse<T>> liveData, java.util.function.Consumer<BaseResponse<T>> consumer) {
        liveData.observeForever(new androidx.lifecycle.Observer<BaseResponse<T>>() {
            @Override
            public void onChanged(BaseResponse<T> response) {
                liveData.removeObserver(this);
                consumer.accept(response);
            }
        });
    }

    public LiveData<BaseResponse<Void>> updateUsername(String nickname) {
        MutableLiveData<BaseResponse<Void>> liveData = new MutableLiveData<>();
        userRepository.updateNickname(nickname).observeForever(response -> {
            if (response != null && response.isSuccess()) {
                this.nickname.setValue(nickname);
            }
            liveData.setValue(response);
        });
        return liveData;
    }

    public LiveData<BaseResponse<Void>> changePassword(String oldPassword, String newPassword) {
        return userRepository.changePassword(oldPassword, newPassword);
    }

    public LiveData<BaseResponse<Void>> deactivate(String password) {
        return userRepository.deactivate(password);
    }

    public LiveData<Boolean> logout() {
        // 使用 AuthRepository 的登出逻辑，它已包含清除本地凭据和服务器请求
        return authRepository.logout();
    }

    public LiveData<BaseResponse<AvatarRepository.AvatarUpdateResult>> uploadAvatar(android.net.Uri imageUri) {
        long userId = SecurePreferences.getUserId();
        if (userId <= 0) {
            MutableLiveData<BaseResponse<AvatarRepository.AvatarUpdateResult>> errorData = new MutableLiveData<>();
            BaseResponse<AvatarRepository.AvatarUpdateResult> error = new BaseResponse<>();
            error.setSuccess(false);
            error.setMessage("用户未登录");
            errorData.setValue(error);
            return errorData;
        }
        
        return avatarRepository.updateAvatar(getApplication(), userId, imageUri);
    }

    private String buildUserMeta(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(user.getId());
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            sb.append(" | ").append(user.getEmail());
        }
        return sb.toString();
    }
}
