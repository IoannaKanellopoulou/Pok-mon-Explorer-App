package com.example.pokmonapp;

public class PokemonDetails {
    private String name;
    private String imageUrl;
    private PokemonStats stats;

    public PokemonDetails() {}

    public PokemonDetails(String name, String imageUrl, PokemonStats stats) {
        this.name = name;
        this.imageUrl = imageUrl;
        this.stats = stats;
    }

    public String getName() { return name; }
    public String getImageUrl() { return imageUrl; }
    public PokemonStats getStats() { return stats; }
}
