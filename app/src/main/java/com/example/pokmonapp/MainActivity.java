package com.example.pokmonapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
//Main screen for listing Pokémon by type and optional search.

public class MainActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {

    // Views
    private Spinner spinnerTypeTop;     // Dropdown to choose Pokémon type
    private SearchView searchView;      // Search input for filtering
    private RecyclerView recycler;      // List to show Pokémon
    private ProgressBar progress;       // Loading indicator
    private Button btnLoadMore;         // Button to fetch more Pokémon

    // Adapter
    private PokemonAdapter adapter;

    // API
    private ApiService api;

    // Spinner data
    private final String[] typesWithHint = new String[]{
            "","Fire","Water","Grass","Electric","Psychic","Ghost","Dragon","Dark","Steel","Fairy"
    };

    // Paging state
    private static final int PAGE_LIMIT = 10;   //Items per page
    private int currentOffset = 0;          //Current pagination offset
    private boolean isLoading = false;      // Prevents duplicate requests
    private boolean isLastPage = false;     // True if no more results from server
    private String selectedType = null;     // Currently selected Pokémon type
    private String currentSearch = null;    // Current search text

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initApi();
        setupSpinner();

        // No data is loaded until a type is selected
    }

    private void initViews() {
        spinnerTypeTop = findViewById(R.id.spinnerTypeTop);
        searchView     = findViewById(R.id.searchView);
        recycler       = findViewById(R.id.recycler);
        progress       = findViewById(R.id.progress);
        btnLoadMore    = findViewById(R.id.btnLoadMore);

        // Set search hint text
        searchView.setQueryHint("Αναζήτηση Pokémon");
        searchView.setOnQueryTextListener(this);

        recycler.setLayoutManager(new LinearLayoutManager(this));

        // Create adapter and set item click behavior
        adapter = new PokemonAdapter();
        adapter.setOnItemClickListener(item -> {
            if (item == null || item.getName() == null) return;
            // Open details screen with Pokémon name
            Intent i = new Intent(MainActivity.this, PokemonDetailsActivity.class);
            i.putExtra("name", item.getName());
            startActivity(i);
        });
        recycler.setAdapter(adapter);


        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy <= 0) return;
                LinearLayoutManager lm = (LinearLayoutManager) rv.getLayoutManager();
                if (lm == null) return;
                int total = lm.getItemCount();
                int lastVisible = lm.findLastVisibleItemPosition();
                if (!isLoading && !isLastPage && lastVisible >= total - 3) {
                    loadMore();
                }
            }
        });

        // Load more button
        btnLoadMore.setOnClickListener(v -> loadMore());
        btnLoadMore.setVisibility(View.GONE);
    }

    private void initApi() {
        api = RetrofitClient.getClient().create(ApiService.class);
    }

    /**
     * Configures the spinner for Pokémon type selection.
     * First item is disabled (acts as a hint).
     */

    private void setupSpinner() {
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, typesWithHint
        ) {
            @Override public boolean isEnabled(int position) { return position != 0; }
            @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) v;
                tv.setTextColor(position == 0 ? 0xFF888888 : 0xFF000000);
                return v;
            }
        };
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTypeTop.setAdapter(typeAdapter);
        spinnerTypeTop.setSelection(0, false);

        // Handle type selection changes
        spinnerTypeTop.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) { // hint
                    selectedType = null;
                    adapter.clear();
                    btnLoadMore.setVisibility(View.GONE);
                    return;
                }
                selectedType = typesWithHint[position];
                currentSearch = normalize(searchView.getQuery());
                loadFirstPage();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    // SearchView
    @Override
    public boolean onQueryTextSubmit(String query) {
        if (selectedType == null) return true;
        currentSearch = normalize(query);
        loadFirstPage();    // Refresh results when search is submitted
        return true;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        if (selectedType == null) return true;
        currentSearch = normalize(newText);
        loadFirstPage();    // Refresh results live as search changes
        return true;
    }


    // Resets pagination and loads the first page of results.
    private void loadFirstPage() {
        currentOffset = 0;
        isLastPage = false;
        setLoading(true);
        fetchPage(true);
    }
    // Loads the next page of results
    private void loadMore() {
        if (isLoading || isLastPage || selectedType == null) return;
        currentOffset += PAGE_LIMIT;
        fetchPage(false);
    }

    // Calls the API to fetch a page of Pokémon.
    private void fetchPage(boolean reset) {
        if (selectedType == null) return;
        isLoading = true;

        api.getPokemonByType(
                selectedType.toLowerCase(),
                currentOffset,
                PAGE_LIMIT,
                currentSearch
        ).enqueue(new Callback<List<PokemonBasic>>() {
            @Override
            public void onResponse(Call<List<PokemonBasic>> call, Response<List<PokemonBasic>> resp) {
                isLoading = false;
                if (reset) setLoading(false);

                if (!resp.isSuccessful() || resp.body() == null) {
                    Toast.makeText(MainActivity.this, "Σφάλμα φόρτωσης", Toast.LENGTH_SHORT).show();
                    return;
                }

                List<PokemonBasic> page = resp.body();

                if (reset) adapter.clear();
                if (page != null && !page.isEmpty()) adapter.addPokemonList(page);

                // Determine if we reached the last page
                isLastPage = page == null || page.size() < PAGE_LIMIT;
                btnLoadMore.setVisibility(isLastPage ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onFailure(Call<List<PokemonBasic>> call, Throwable t) {
                isLoading = false;
                if (reset) setLoading(false);
                Toast.makeText(MainActivity.this, "Αποτυχία σύνδεσης", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Normalizes CharSequence input into trimmed String or null if empty.
    private String normalize(CharSequence cs) {
        if (cs == null) return null;
        String s = cs.toString().trim();
        return s.isEmpty() ? null : s;
    }

    // Toggles the loading indicator and list visibility.
    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        recycler.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
        btnLoadMore.setEnabled(!loading);
    }
}
