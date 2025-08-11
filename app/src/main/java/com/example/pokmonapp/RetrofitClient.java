package com.example.pokmonapp;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


/**
 * Singleton helper class to create and configure a Retrofit instance.
 *
 * This class:
 *  - Defines the base URL of your API
 *  - Configures HTTP logging for debugging network requests
 *  - Sets connection and read timeouts
 *  - Uses Gson for JSON serialization/deserialization
 */


public class RetrofitClient {

    // Holds a single Retrofit instance (singleton pattern)
    private static Retrofit retrofit;

    // Base URL for API requests
    // 10.0.2.2 points to localhost of the host machine when using Android Emulator
    private static final String BASE_URL = "http://10.0.2.2:8080/";

    // Returns the singleton Retrofit instance.
    // Creates it if it doesn't already exist.
    public static Retrofit getClient() {
        if (retrofit == null) {
            // This logs all HTTP request/response data for debugging purposes
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(log)                        // Add logging
                    .connectTimeout(20, TimeUnit.SECONDS)       // Max time to establish a connection
                    .readTimeout(20, TimeUnit.SECONDS)          // Max time to wait for data
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }
}
