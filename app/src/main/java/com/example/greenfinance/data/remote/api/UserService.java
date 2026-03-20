package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.response.BaseResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;

public interface UserService {
    @GET("user/profile")
    Call<BaseResponse<User>> getProfile();

    @PUT("user/profile")
    Call<BaseResponse<User>> updateProfile(@Body User user);

    @Multipart
    @POST("user/avatar")
    Call<BaseResponse<User>> uploadAvatar(
            @Part("userId") RequestBody userId,
            @Part MultipartBody.Part file
    );

    @POST("user/cancel-deactivation")
    Call<BaseResponse<Object>> cancelDeactivation();
}

