package com.example.greenfinance.presentation.profile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.User;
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
        observeOnce(userRepository.getProfile(), response -> {
            isLoadingProfile.setValue(false);
            if (response != null && response.isSuccess() && response.getData() != null) {
                User user = response.getData();
                if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                    nickname.setValue(user.getUsername());
                    repository.setNickname(user.getUsername());
                }
                String meta = buildUserMeta(user);
                userMeta.setValue(meta);
            } else {
                message.setValue("获取个人信息失败，请检查网络");
            }
        });

        observeOnce(systemConfigRepository.getFirstDayOfMonth(), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                int day = response.getData();
                if (day >= 1 && day <= 28) {
                    SecurePreferences.setBillMonthStartDay(day);
                    firstDayOfMonth.setValue(day);
                }
            }
        });

        observeOnce(systemConfigRepository.getConfigValue("week_start_day"), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                try {
                    int day = Integer.parseInt(response.getData().trim());
                    SecurePreferences.setWeekStartDay(day);
                    weekStartDay.setValue(day);
                } catch (Exception ignored) {
                }
            }
        });

        observeOnce(systemConfigRepository.getConfigValue("ai_recognition_enabled"), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                boolean enabled = "1".equals(response.getData().trim()) || "true".equalsIgnoreCase(response.getData().trim());
                repository.setAiEnabled(enabled);
                aiEnabled.setValue(enabled);
            }
        });

        observeOnce(systemConfigRepository.getConfigValue("autoCreateCategory"), response -> {
            if (response != null && response.isSuccess() && response.getData() != null) {
                boolean enabled = "1".equals(response.getData().trim()) || "true".equalsIgnoreCase(response.getData().trim());
                repository.setAutoCreateCategoryEnabled(enabled);
                autoCreateCategory.setValue(enabled);
            }
        });
    }

    public LiveData<com.example.greenfinance.data.remote.response.BaseResponse<AvatarRepository.AvatarUpdateResult>> uploadAvatar(android.net.Uri uri) {
        Long userId = SecurePreferences.getUserId();
        if (userId == null || userId <= 0) {
            MutableLiveData<com.example.greenfinance.data.remote.response.BaseResponse<AvatarRepository.AvatarUpdateResult>> liveData = new MutableLiveData<>();
            com.example.greenfinance.data.remote.response.BaseResponse<AvatarRepository.AvatarUpdateResult> error = new com.example.greenfinance.data.remote.response.BaseResponse<>();
            error.setSuccess(false);
            error.setMessage("请先登录");
            liveData.setValue(error);
            return liveData;
        }
        return avatarRepository.updateAvatar(getApplication(), userId, uri);
    }

    public LiveData<com.example.greenfinance.data.remote.response.BaseResponse<User>> updateUsername(String username) {
        User bo = new User();
        bo.setUsername(username);
        return userRepository.updateProfile(bo);
    }

    public LiveData<Boolean> logout() {
        return authRepository.logout();
    }

    public LiveData<AuthResult> changePassword(String oldPassword, String newPassword) {
        if (oldPassword == null || oldPassword.isEmpty()) {
            MutableLiveData<AuthResult> result = new MutableLiveData<>();
            result.setValue(new AuthResult(false, "旧密码不能为空", null));
            return result;
        }
        if (newPassword == null || newPassword.length() < 6) {
            MutableLiveData<AuthResult> result = new MutableLiveData<>();
            result.setValue(new AuthResult(false, "新密码长度不能少于 6 位", null));
            return result;
        }
        return authRepository.changePassword(oldPassword, newPassword);
    }

    public LiveData<AuthResult> deactivate(String password) {
        if (password == null || password.isEmpty()) {
            MutableLiveData<AuthResult> result = new MutableLiveData<>();
            result.setValue(new AuthResult(false, "密码不能为空", null));
            return result;
        }
        return authRepository.deactivate(password);
    }

    private String buildUserMeta(User user) {
        String idPart = user.getId() > 0 ? ("ID: " + user.getId()) : "";
        String emailPart = user.getEmail() != null && !user.getEmail().isEmpty() ? ("  邮箱：" + user.getEmail()) : "";
        String phonePart = user.getPhone() != null && !user.getPhone().isEmpty() ? ("  手机：" + user.getPhone()) : "";
        String meta = (idPart + emailPart + phonePart).trim();
        return meta.isEmpty() ? "未获取到用户信息" : meta;
    }

    private <T> void observeOnce(LiveData<T> liveData, androidx.lifecycle.Observer<T> observer) {
        androidx.lifecycle.Observer<T> wrapper = new androidx.lifecycle.Observer<T>() {
            @Override
            public void onChanged(T t) {
                liveData.removeObserver(this);
                observer.onChanged(t);
            }
        };
        liveData.observeForever(wrapper);
    }
}
