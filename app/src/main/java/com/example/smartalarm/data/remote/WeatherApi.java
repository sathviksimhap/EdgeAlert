package com.example.smartalarm.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherApi {
    // Mock endpoint
    @GET("weather")
    Call<WeatherResponse> getCurrentWeather(@Query("lat") double lat, @Query("lon") double lon);
    
    class WeatherResponse {
        public String condition; // "Rain", "Clear", "Snow"
    }
}
