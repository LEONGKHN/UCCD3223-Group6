package com.example.group6.network;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("random")
    Call<TipResponse> getRandomTip();
}
