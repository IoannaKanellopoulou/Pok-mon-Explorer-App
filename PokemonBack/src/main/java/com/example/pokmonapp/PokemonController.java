package com.example.pokmonapp;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * REST Controller for Pokémon API endpoints.
 *
 * It handles HTTP requests for listing Pokémon by type and fetching details for a single Pokémon.
 * All endpoints are accessible under the path "/api/pokemon".
 *
 * CORS is enabled for all origins so the Android frontend can make requests without restrictions.
 */


@RestController
@RequestMapping("/api/pokemon")
@CrossOrigin(origins = "*")
public class PokemonController {

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    // Health check endpoint.
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("ok", "true");
    }

    //Get pokemon type/{type}
    @GetMapping("/type/{type}")
    public List<PokemonBasic> byType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search
    ) {
        // Normalize inputs and pass downstream
        return service.listByType(type, offset, limit, search);
    }

    // Fetches full details for a single Pokémon by name.
    @GetMapping("/details/{name}")
    public PokemonDetails details(@PathVariable String name) {
        return service.details(name);
    }
}
