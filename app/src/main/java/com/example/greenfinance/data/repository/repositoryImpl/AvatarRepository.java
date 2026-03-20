package com.example.greenfinance.data.repository.repositoryImpl;

import android.content.Context;
import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.greenfinance.common.avatar.AvatarManager;
import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.example.greenfinance.data.remote.api.UserService;
import com.example.greenfinance.data.remote.response.BaseResponse;

import java.io.File;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AvatarRepository {
    private final UserService userService;
    private final AvatarManager avatarManager;

    public AvatarRepository() {
        this(ApiClient.getUserService(), new AvatarManager());
    }

    public AvatarRepository(UserService userService, AvatarManager avatarManager) {
        this.userService = userService;
        this.avatarManager = avatarManager;
    }

    public LiveData<BaseResponse<AvatarUpdateResult>> updateAvatar(Context context, long userId, Uri sourceUri) {
        MutableLiveData<BaseResponse<AvatarUpdateResult>> liveData = new MutableLiveData<>();
        if (context == null || sourceUri == null || userId <= 0) {
            BaseResponse<AvatarUpdateResult> error = new BaseResponse<>();
            error.setSuccess(false);
            error.setMessage("参数错误");
            liveData.setValue(error);
            return liveData;
        }

        // 1. 校验图片大小和格式 (在此处简单校验，UI层也有校验)
        // 2. 压缩并保存到本地指定目录
        File avatarFile;
        try {
            avatarFile = avatarManager.compressToAvatarFile(context, sourceUri, userId);
        } catch (Exception e) {
            BaseResponse<AvatarUpdateResult> error = new BaseResponse<>();
            error.setSuccess(false);
            error.setMessage("头像处理失败，请检查存储权限");
            liveData.setValue(error);
            return liveData;
        }

        // 3. 调用更新接口，传递本地文件
        RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), avatarFile);
        MultipartBody.Part bodyPart = MultipartBody.Part.createFormData("file", avatarFile.getName(), requestFile);

        userService.uploadAvatar(userIdBody, bodyPart).enqueue(new Callback<BaseResponse<User>>() {
            @Override
            public void onResponse(Call<BaseResponse<User>> call, Response<BaseResponse<User>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    BaseResponse<AvatarUpdateResult> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage("更新头像失败 (HTTP " + response.code() + ")");
                    liveData.setValue(error);
                    return;
                }

                BaseResponse<User> body = response.body();
                if (!body.isSuccess()) {
                    BaseResponse<AvatarUpdateResult> error = new BaseResponse<>();
                    error.setSuccess(false);
                    error.setMessage(body.getMessage() != null ? body.getMessage() : "更新头像失败");
                    liveData.setValue(error);
                    return;
                }

                // 4. 更新本地缓存
                User updatedUser = body.getData();
                String remoteUrl = buildAvatarUrl(updatedUser != null ? updatedUser.getAvatarPath() : null);
                
                SecurePreferences.saveAvatarLocalPath(avatarFile.getAbsolutePath());
                if (updatedUser != null && updatedUser.getAvatarPath() != null) {
                    SecurePreferences.saveAvatarRemotePath(updatedUser.getAvatarPath());
                }
                SecurePreferences.saveAvatarUri(remoteUrl);
                String remotePath = updatedUser != null ? updatedUser.getAvatarPath() : null;
                
                AvatarUpdateResult result = new AvatarUpdateResult();
                result.localAbsolutePath = avatarFile.getAbsolutePath();
                result.remotePath = updatedUser != null ? updatedUser.getAvatarPath() : null;
                result.remoteUrl = remoteUrl;

                BaseResponse<AvatarUpdateResult> ok = new BaseResponse<>();
                ok.setSuccess(true);
                ok.setCode(body.getCode());
                ok.setMessage(body.getMessage());
                ok.setData(result);
                liveData.setValue(ok);
            }

            @Override
            public void onFailure(Call<BaseResponse<User>> call, Throwable t) {
                BaseResponse<AvatarUpdateResult> error = new BaseResponse<>();
                error.setSuccess(false);
                error.setMessage("网络异常，请稍后重试");
                liveData.setValue(error);
            }
        });

        return liveData;
    }

    public static String parseAvatarPath(Object data) {
        if (data == null) {
            return null;
        }
        if (data instanceof String) {
            return String.valueOf(data);
        }
        if (data instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) data;
            Object p = map.get("avatar_path");
            if (p != null) return String.valueOf(p);
            p = map.get("avatarPath");
            if (p != null) return String.valueOf(p);
            p = map.get("filePath");
            if (p != null) return String.valueOf(p);
        }
        return null;
    }

    public static String buildAvatarUrl(String avatarPath) {
        if (avatarPath == null || avatarPath.trim().isEmpty()) {
            return null;
        }
        String p = avatarPath.trim();
        if (p.startsWith("http://") || p.startsWith("https://")) {
            return p;
        }
        String base = ApiClient.getBaseUrl();
        if (base.endsWith("/api/")) {
            base = base.substring(0, base.length() - 5);
        }
        if (p.startsWith("/")) {
            return base + p;
        }
        return base + "/" + p;
    }

    public static final class AvatarUpdateResult {
        public String localAbsolutePath;
        public String remotePath;
        public String remoteUrl;
    }
}
