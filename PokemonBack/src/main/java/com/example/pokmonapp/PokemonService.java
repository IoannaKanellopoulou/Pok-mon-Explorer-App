package com.example.pokmonapp;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for Pokémon App.
 *
 * This class acts as a bridge between the controller (HTTP endpoints) and the repository (data fetching from PokeAPI).
 *
 * Responsibilities:
 *  - Call repository methods to fetch data
 *  - Optionally, apply business logic before returning results
 */

@Service
public class PokemonService {
    // Reference to the repository that handles actual data fetching
    private final PokemonRepository repo;

    // Constructor
    public PokemonService(PokemonRepository repo) {
        this.repo = repo;
    }

    // Get a paginated list of Pokémon of a specific type.
    public List<PokemonBasic> listByType(String type, int offset, int limit, String search) {
        return repo.listByType(type, offset, limit, search);
    }

    // Get full details for a single Pokémon.
    public PokemonDetails details(String name) {
        return repo.details(name);
    }
}
