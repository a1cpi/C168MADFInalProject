package com.c168.madproject;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface SerpApi {

    @GET("search.json?engine=google_shopping")
    Call<JsonObject> searchShopping(
            @Query("q") String query,
            @Query("gl") String countryCode,
            @Query("hl") String languageCode,
            @Query("currency") String currencyCode,
            @Query("api_key") String apiKey
    );
}
