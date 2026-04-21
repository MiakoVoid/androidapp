package com.example.greenfinance.data.remote.api;

import com.example.greenfinance.data.model.User;
import com.example.greenfinance.data.remote.response.BaseResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;

public interface UserService {
    @GET("user/profile")
    Call<BaseResponse<User>> getProfile();

    @PUT("user/profile")
    Call<BaseResponse<User>> updateProfile(@Body User user);

}

