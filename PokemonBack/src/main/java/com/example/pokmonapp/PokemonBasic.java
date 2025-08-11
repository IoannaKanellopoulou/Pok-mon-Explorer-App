package com.example.pokmonapp;

public class PokemonBasic {
    private String name;
    private String url; // image url for list item

    public PokemonBasic() {}

    public PokemonBasic(String name, String url) {
        this.name = name;
        this.url = url;
    }

    public String getName() { return name; }
    public String getUrl() { return url; }
}
