package com.example.pokmonapp;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

//Retrofit API interface for communicating with the Pokémon backend.
//Each method here represents an API call

public interface ApiService {
    //Fetches a list of Pokémon for a given type.

    @GET("api/pokemon/type/{type}")
    Call<List<PokemonBasic>> getPokemonByType(
            @Path("type") String type,
            @Query("offset") int offset,
            @Query("limit") int limit,
            @Query("search") String search
    );

    //Fetches detailed information about a specific Pokémon by name.

    @GET("api/pokemon/details/{name}")
    Call<PokemonDetails> getPokemonDetails(@Path("name") String name);
}

