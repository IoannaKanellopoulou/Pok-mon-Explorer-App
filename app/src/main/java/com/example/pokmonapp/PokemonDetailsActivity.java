package com.example.pokmonapp;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * Activity that shows details of a selected Pokémon.
 *
 *  - Toolbar with back navigation
 *  - Shows Pokémon name, HP, Attack, Defense
 *  - Loads Pokémon image
 *  - Fetches details from API based on the Pokémon name received from Intent
 */

public class PokemonDetailsActivity extends AppCompatActivity {

    private ApiService api;

    // Details views
    private ImageView imageView;
    private TextView txtName, txtHp, txtAttack, txtDefense;
    private ProgressBar progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pokemon_details);

        // Toolbar + back arrow
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            // Enable the back arrow
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("");
        }
        // Back arrow click
        toolbar.setNavigationOnClickListener(v -> finish());

        // Details views
        imageView = findViewById(R.id.imageView);
        txtName = findViewById(R.id.txtName);
        txtHp = findViewById(R.id.txtHp);
        txtAttack = findViewById(R.id.txtAttack);
        txtDefense =findViewById(R.id.txtDefense);
        progress  = findViewById(R.id.detailsProgress);

        // API
        api = RetrofitClient.getClient().create(ApiService.class);

        // Get Pokémon name from the Intent
        String name = getIntent().getStringExtra("name");
        if (name == null || name.trim().isEmpty()) {
            Toast.makeText(this, "Δεν δόθηκε όνομα Pokémon", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Fetch details for this Pokémon
        fetchDetails(name);
    }

    // Handle toolbar menu item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // If the back arrow is pressed, finish this activity
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    //Fetches Pokémon details from the API and updates the UI.
    private void fetchDetails(String name) {
        setLoading(true);
        api.getPokemonDetails(name).enqueue(new Callback<PokemonDetails>() {
            @Override
            public void onResponse(Call<PokemonDetails> call, Response<PokemonDetails> response) {
                setLoading(false);
                Log.d("API", "DETAILS status=" + response.code());

                // Error handling for unsuccessful responses or missing data
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(PokemonDetailsActivity.this, "Σφάλμα (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    return;
                }
                PokemonDetails d = response.body();
                txtName.setText(capitalize(d.getName()));

                if (d.getStats() != null) {
                    txtHp.setText("HP: " + d.getStats().getHp());
                    txtAttack.setText("Attack: " + d.getStats().getAttack());
                    txtDefense.setText("Defense: " + d.getStats().getDefense());
                }

                String img = d.getImageUrl();
                if (img != null && !img.isEmpty()) {
                    Picasso.get().load(img).into(imageView);
                } else {
                    imageView.setImageDrawable(null);
                }
            }

            @Override
            public void onFailure(Call<PokemonDetails> call, Throwable t) {
                setLoading(false);
                Log.e("API", "DETAILS failed", t);
                Toast.makeText(PokemonDetailsActivity.this, "Αποτυχία φόρτωσης", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Shows or hides the loading progress bar
    private void setLoading(boolean loading) {
        if (progress != null) progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    // Capitalizes the first letter of the Pokémon's name.
    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
