package com.example.pokmonapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Repository layer for interacting with the external PokeAPI.
 *
 *  Fetch Pokémon data from https://pokeapi.co/api/v2/
 *  Parse JSON responses into Java objects
 *  Apply filtering, sorting, and pagination
 */

@Repository
public class PokemonRepository {

    // URL of the PokeAPI
    private static final String BASE = "https://pokeapi.co/api/v2/";
    private final RestTemplate http;       // HTTP client for API calls
    private final ObjectMapper mapper = new ObjectMapper();

    public PokemonRepository(RestTemplate http) {
        this.http = http;
    }

    public List<PokemonBasic> listByType(String type, int offset, int limit, String search) {
        try {
            if (search == null) search = "";
            search = search.toLowerCase(Locale.ROOT);

            // get type payload
            String typeJson = http.getForObject(BASE + "type/{type}", String.class, type);
            JsonNode root = mapper.readTree(typeJson);

            // collect pokemon names of that type
            List<String> names = new ArrayList<>();
            for (JsonNode p : root.withArray("pokemon")) {
                JsonNode pn = p.get("pokemon");
                if (pn != null && pn.get("name") != null) {
                    String n = pn.get("name").asText();
                    if (n != null) names.add(n);
                }
            }

            // deterministic order
            names = names.stream().sorted(Comparator.naturalOrder()).collect(Collectors.toList());

            // filter by search
            if (!search.isEmpty()) {
                String s = search;
                names = names.stream().filter(n -> n.toLowerCase(Locale.ROOT).contains(s)).collect(Collectors.toList());
            }

            // pagination
            int from = Math.max(0, Math.min(offset, names.size()));
            int to = Math.max(from, Math.min(from + limit, names.size()));
            List<String> page = names.subList(from, to);

            // fetch minimal info for each (image)
            List<PokemonBasic> result = new ArrayList<>();
            for (String name : page) {
                String pj = http.getForObject(BASE + "pokemon/{name}", String.class, name);
                JsonNode pr = mapper.readTree(pj);

                // Get official artwork, fallback to front_default if not available
                String image = null;
                JsonNode official = pr.path("sprites").path("other").path("official-artwork").path("front_default");
                if (!official.isMissingNode() && !official.isNull()) image = official.asText();
                if (image == null || image.isEmpty()) {
                    JsonNode front = pr.path("sprites").path("front_default");
                    if (!front.isMissingNode() && !front.isNull()) image = front.asText();
                }
                if (image == null) image = "";

                result.add(new PokemonBasic(name, image));
            }
            return result;

        } catch (Exception e) {
            // log if you want, but never explode the whole endpoint
            return List.of(); // safe empty list on error
        }
    }

    public PokemonDetails details(String name) {
        try {
            String pj = http.getForObject(BASE + "pokemon/{name}", String.class, name);
            JsonNode pr = mapper.readTree(pj);

            // image
            String image = null;
            JsonNode official = pr.path("sprites").path("other").path("official-artwork").path("front_default");
            if (!official.isMissingNode() && !official.isNull()) image = official.asText();
            if (image == null || image.isEmpty()) {
                JsonNode front = pr.path("sprites").path("front_default");
                if (!front.isMissingNode() && !front.isNull()) image = front.asText();
            }
            if (image == null) image = "";

            // stats by name (όχι index)
            int hp = 0, attack = 0, defense = 0;
            for (JsonNode s : pr.withArray("stats")) {
                String statName = s.path("stat").path("name").asText("");
                int base = s.path("base_stat").asInt(0);
                switch (statName) {
                    case "hp" -> hp = base;
                    case "attack" -> attack = base;
                    case "defense" -> defense = base;
                }
            }
            return new PokemonDetails(name, image, new PokemonStats(hp, attack, defense));

        } catch (Exception e) {
            // return a minimal object to avoid 500
            return new PokemonDetails(name, "", new PokemonStats(0, 0, 0));
        }
    }
}
