package com.example.smartalarm.di;

import com.example.smartalarm.data.remote.WeatherApi;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import retrofit2.Call;
import retrofit2.mock.Calls;
import javax.inject.Singleton;
import java.io.IOException;

@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    @Provides
    @Singleton
    public WeatherApi provideWeatherApi() {
        // Return a manual mock for now
        return new WeatherApi() {
            @Override
            public Call<WeatherResponse> getCurrentWeather(double lat, double lon) {
                WeatherResponse mockResponse = new WeatherResponse();
                mockResponse.condition = "Rain"; // Hardcoded for testing
                return Calls.response(mockResponse);
            }
        };
    }
}
